package com.tweetarchive.main.model.DTO;

import java.time.LocalDateTime;
import java.util.List;

public record CollectionExportDTO(
        String collectionName,
        String owner,
        LocalDateTime exportedAt,
        List<ExportedTweetDTO> tweets) {
}
