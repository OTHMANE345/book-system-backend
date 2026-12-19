package com.book.dto.cookbook;

import com.book.model.domain.CookBookStatus;
import com.book.model.domain.Cuisine;
import com.book.model.domain.Currency;
import com.book.model.domain.Difficulty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record CookBookDetailResponse(
        UUID id,
        String title,
        String author,
        String description,
        Cuisine cuisine,
        Difficulty difficulty,
        BigDecimal price,
        Currency currency,
        Set<String> tags,
        boolean drmProtected,
        CookBookStatus status,
        boolean hasCover,
        String pdfFileName,
        Long pdfSize,
        List<StepResponse> steps,
        Double ratingAverage,
        int ratingCount,
        /* true si l'utilisateur connecté est l'auteur (le front masque alors le formulaire d'avis). */
        boolean mine,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
