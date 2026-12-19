package com.taguig.pup.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record BlogResponse(
        Long id,
        String title,
        String description,
        String body,
        UserSummaryResponse author,
        CategoryResponse category,
        List<TagResponse> tags,
        LocalDateTime createdAt
) {
}
