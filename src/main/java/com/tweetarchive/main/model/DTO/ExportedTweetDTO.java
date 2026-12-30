package com.tweetarchive.main.model.DTO;

import java.time.LocalDateTime;

public record ExportedTweetDTO(String url, LocalDateTime addedAt) {
}
