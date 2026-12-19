package com.book.dto.cookbook;

import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

/**
 * Une étape envoyée par le front.
 * {@code id} null = nouvelle étape ; sinon = étape existante à mettre à jour.
 * L'ordre de la liste détermine la position.
 */
public record StepRequest(
        UUID id,

        @NotBlank(message = "L'instruction est obligatoire")
        @Size(max = 4000, message = "L'instruction ne doit pas dépasser 4000 caractères")
        String instruction,

        @Min(value = 0, message = "Le minuteur ne peut pas être négatif")
        @Max(value = 1440, message = "Le minuteur ne peut pas dépasser 24h")
        Integer timerMinutes,

        @Size(max = 30, message = "30 ingrédients maximum par étape")
        List<@NotBlank @Size(max = 80) String> ingredients
) {}
