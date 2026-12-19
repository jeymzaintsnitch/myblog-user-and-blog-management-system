package com.taguig.pup.dto.response;

import java.time.LocalDateTime;

public record TrashBlogResponse(
        Long id,
        String title,
        UserSummaryResponse author,
        LocalDateTime deletedAt
) {
}
