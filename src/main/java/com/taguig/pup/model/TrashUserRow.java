package com.taguig.pup.model;

import java.time.LocalDateTime;

public record TrashUserRow(Long id, String name, LocalDateTime deletedAt) {
}
