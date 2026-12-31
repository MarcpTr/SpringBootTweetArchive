package com.tweetarchive.main.service;

import com.tweetarchive.main.exceptions.AuthenticationException;
import com.tweetarchive.main.exceptions.ResourceNotFoundException;
import com.tweetarchive.main.model.Collection;
import com.tweetarchive.main.model.CustomUserDetails;
import com.tweetarchive.main.model.Tweet;
import com.tweetarchive.main.model.TweetContent;
import com.tweetarchive.main.model.enums.AddTweetResult;
import com.tweetarchive.main.model.enums.ErrorCode;
import com.tweetarchive.main.repository.CollectionRepository;
import com.tweetarchive.main.repository.TweetContentRepository;
import com.tweetarchive.main.repository.TweetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequiredArgsConstructor
@Service
public class TweetService {

    private static final Pattern TWEET_URL_PATTERN = Pattern.compile(
            "^https?://(?:www\\.)?(?:x\\.com|twitter\\.com)/([A-Za-z0-9_]+)/status/(\\d+)/?$",
            Pattern.CASE_INSENSITIVE);

    private final TweetRepository tweetRepository;
    private final CollectionRepository collectionRepository;
    private final TweetContentRepository tweetContentRepository;
    private final RestTemplate restTemplate;

    public Optional<Tweet> findById(long id) {
        return tweetRepository.findById(id);
    }

    @Transactional
    public AddTweetResult addTweetToCollection(long collectionId, String tweetLink) {
        Collection collection = collectionRepository
                .findByIdAndUserId(collectionId, getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.COLLECTION_NOT_FOUND));

        Matcher matcher = TWEET_URL_PATTERN.matcher(tweetLink);
        if (!matcher.matches()) {
            return AddTweetResult.NOT_FOUND;
        }

        String username = matcher.group(1);
        String tweetId = matcher.group(2);
        String canonicalUrl = "https://x.com/" + username + "/status/" + tweetId;

        if (tweetRepository.findByContent_TweetIdAndCollection_Id(tweetId, collectionId).isPresent()) {
            return AddTweetResult.ALREADY_EXISTS;
        }

        TweetContent content = tweetContentRepository.findByTweetId(tweetId).orElse(null);
        if (content == null) {
            EmbedResult embedResult = obtenerEmbedHtml(canonicalUrl);
            if (embedResult.result() != AddTweetResult.SUCCESS) {
                return embedResult.result();
            }

            content = new TweetContent();
            content.setTweetId(tweetId);
            content.setUrl(canonicalUrl);
            content.setEmbedHtml(embedResult.html());
            content.setCreatedAt(LocalDateTime.now());
            content = tweetContentRepository.save(content);
        }

        Tweet tweet = new Tweet();
        tweet.setTweet(canonicalUrl);
        tweet.setCollection(collection);
        tweet.setContent(content);
        tweet.setCreatedAt(LocalDateTime.now());
        tweetRepository.save(tweet);

        return AddTweetResult.SUCCESS;
    }

    public void delete(Tweet tweet) {
        tweetRepository.delete(tweet);
    }

    private EmbedResult obtenerEmbedHtml(String tweetUrl) {
        try {
            String oembedUrl = "https://publish.twitter.com/oembed?url=" + tweetUrl;
            Map<?, ?> response = restTemplate.getForObject(URI.create(oembedUrl), Map.class);

            if (response == null || !(response.get("html") instanceof String html) || html.isBlank()) {
                return new EmbedResult(AddTweetResult.NOT_FOUND, null);
            }

            return new EmbedResult(AddTweetResult.SUCCESS, html);

        } catch (HttpClientErrorException.TooManyRequests e) {
            return new EmbedResult(AddTweetResult.RATE_LIMITED, null);
        } catch (HttpClientErrorException.NotFound e) {
            return new EmbedResult(AddTweetResult.NOT_FOUND, null);
        } catch (HttpClientErrorException e) {
            // Un enlace que X rechaza como inválido/no disponible no debe ocultar
            // errores de infraestructura como si el tweet no existiera.
            HttpStatusCode status = e.getStatusCode();
            if (status.value() == 400 || status.value() == 404) {
                return new EmbedResult(AddTweetResult.NOT_FOUND, null);
            }
            return new EmbedResult(AddTweetResult.TEMPORARY_ERROR, null);
        } catch (HttpServerErrorException | ResourceAccessException e) {
            return new EmbedResult(AddTweetResult.TEMPORARY_ERROR, null);
        }
    }

    private record EmbedResult(AddTweetResult result, String html) {}

    private Long getUserId() {
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (principal instanceof CustomUserDetails user) {
            return user.getId();
        }

        throw new AuthenticationException(ErrorCode.AUTHENTICATED_ERROR);
    }
}
