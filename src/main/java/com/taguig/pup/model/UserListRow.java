package com.taguig.pup.model;

import java.time.LocalDateTime;

public record UserListRow(
        Long id,
        String name,
        String email,
        Long statusId,
        String statusName,
        Long blogCount,
        LocalDateTime createdAt
) {
}
