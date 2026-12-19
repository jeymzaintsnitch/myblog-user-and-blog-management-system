package com.taguig.pup.dto.response;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        Long blogId,
        UserSummaryResponse commenter,
        String body,
        LocalDateTime createdAt
) {
}
