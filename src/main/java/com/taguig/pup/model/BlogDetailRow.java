package com.taguig.pup.model;

import java.time.LocalDateTime;

public record BlogDetailRow(
        Long id,
        Long userId,
        String authorName,
        Long categoryId,
        String categoryName,
        String title,
        String description,
        String body,
        LocalDateTime createdAt
) {
}
