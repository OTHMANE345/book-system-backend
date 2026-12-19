package com.book.dto.review;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        int rating,
        String comment,
        /* Nom public de l'auteur de l'avis (jamais son email). */
        String reviewerName,
        boolean mine,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
