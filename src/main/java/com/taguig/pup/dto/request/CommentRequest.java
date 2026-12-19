package com.taguig.pup.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotNull(message = "User is required")
        Long userId,

        @NotBlank(message = "Comment body is required")
        @Size(max = 1000, message = "Comment must not exceed 1000 characters")
        String body
) {
}
