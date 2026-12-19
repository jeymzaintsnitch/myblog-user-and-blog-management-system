package com.taguig.pup.model;

import java.time.LocalDateTime;

public record BlogListRow(
        Long id,
        Long userId,
        String authorName,
        Long categoryId,
        String categoryName,
        String title,
        String description,
        LocalDateTime createdAt
) {
}
