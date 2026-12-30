package com.tweetarchive.main.service;

import com.tweetarchive.main.model.Collection;
import com.tweetarchive.main.model.User;
import com.tweetarchive.main.model.enums.Role;
import com.tweetarchive.main.repository.CollectionLikeRepository;
import com.tweetarchive.main.repository.CollectionRepository;
import com.tweetarchive.main.repository.TweetRepository;
import com.tweetarchive.main.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository userRepository;
    private final CollectionRepository collectionRepository;
    private final TweetRepository tweetRepository;
    private final CollectionLikeRepository likeRepository;

    public List<User> findUsers(String query) {
        if (query == null || query.isBlank()) return userRepository.findAll();
        return userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query);
    }

    public List<Collection> findCollections(String query) {
        if (query == null || query.isBlank()) return collectionRepository.findAll();
        return collectionRepository.findByNameContainingIgnoreCase(query);
    }

    public long countUsers() { return userRepository.count(); }
    public long countCollections() { return collectionRepository.count(); }
    public long countTweets() { return tweetRepository.count(); }

    @Transactional
    public void updateUserRole(Long userId, Role role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setRole(role);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Collection> collections = collectionRepository.findAll()
                .stream()
                .filter(collection -> collection.getUser().getId().equals(userId))
                .toList();

        for (Collection collection : collections) {
            tweetRepository.deleteByCollectionId(collection.getId());
            likeRepository.deleteByCollectionId(collection.getId());
            collectionRepository.delete(collection);
        }

        likeRepository.deleteAll(likeRepository.findByUserId(userId));
        userRepository.delete(user);
    }

    @Transactional
    public void updateCollectionVisibility(Long collectionId, boolean isPublic) {
        Collection collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new IllegalArgumentException("Collection not found"));
        collection.setPublic(isPublic);
    }

    @Transactional
    public void deleteCollection(Long collectionId) {
        Collection collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new IllegalArgumentException("Collection not found"));
        tweetRepository.deleteByCollectionId(collectionId);
        likeRepository.deleteByCollectionId(collectionId);
        collectionRepository.delete(collection);
    }
}
