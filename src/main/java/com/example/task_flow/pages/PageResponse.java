package com.example.task_flow.pages;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        int currentPage,
        int size,
        int totalPages,
        long totalItems
) {
}
