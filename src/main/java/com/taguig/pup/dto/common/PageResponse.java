package com.taguig.pup.dto.common;

import java.util.List;

public record PageResponse<T>(
        List<T> items,
        int currentPage,
        int totalPages,
        long totalItems
) {
}
