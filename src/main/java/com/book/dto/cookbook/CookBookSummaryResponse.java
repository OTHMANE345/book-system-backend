package com.book.dto.cookbook;

import com.book.model.domain.CookBookStatus;
import com.book.model.domain.Cuisine;
import com.book.model.domain.Currency;
import com.book.model.domain.Difficulty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/** Vue allégée utilisée dans la liste paginée. */
public record CookBookSummaryResponse(
        UUID id,
        String title,
        String author,
        Cuisine cuisine,
        Difficulty difficulty,
        BigDecimal price,
        Currency currency,
        CookBookStatus status,
        boolean hasCover,
        int stepCount,
        Double ratingAverage,
        int ratingCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
