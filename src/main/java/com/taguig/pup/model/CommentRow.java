package com.taguig.pup.model;

import java.time.LocalDateTime;

public record CommentRow(
        Long id,
        Long blogId,
        Long userId,
        String commenterName,
        String body,
        LocalDateTime createdAt
) {
}
