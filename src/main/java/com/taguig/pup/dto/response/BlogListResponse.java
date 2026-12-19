package com.taguig.pup.dto.response;

import java.time.LocalDateTime;

public record BlogListResponse(
        Long id,
        String title,
        String description,
        UserSummaryResponse author,
        CategoryResponse category,
        LocalDateTime createdAt
) {
}
