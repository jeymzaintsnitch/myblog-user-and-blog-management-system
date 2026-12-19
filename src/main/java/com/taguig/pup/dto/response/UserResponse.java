package com.taguig.pup.dto.response;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        StatusResponse status,
        long blogCount,
        LocalDateTime createdAt
) {
}
