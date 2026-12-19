package com.taguig.pup.model;

import java.time.LocalDateTime;

public record UserRow(
        Long id,
        String name,
        String email,
        Long statusId,
        LocalDateTime createdAt,
        LocalDateTime deletedAt
) {
}
