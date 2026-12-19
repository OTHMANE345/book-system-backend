package com.book.dto.common;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Représentation stable d'une page de résultats.
 * On n'expose pas directement {@link Page} : sa sérialisation JSON n'est pas garantie stable par Spring Data.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
