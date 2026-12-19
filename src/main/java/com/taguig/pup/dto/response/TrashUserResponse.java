package com.taguig.pup.dto.response;

import java.time.LocalDateTime;

public record TrashUserResponse(
        Long id,
        String name,
        LocalDateTime deletedAt
) {
}
