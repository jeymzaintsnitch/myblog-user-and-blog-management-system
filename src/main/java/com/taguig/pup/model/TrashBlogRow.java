package com.taguig.pup.model;

import java.time.LocalDateTime;

public record TrashBlogRow(
        Long id,
        String title,
        Long userId,
        String authorName,
        LocalDateTime deletedAt
) {
}
