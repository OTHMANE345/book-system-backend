package com.book.dto.cookbook;

import com.book.model.domain.Cuisine;
import com.book.model.domain.Currency;
import com.book.model.domain.Difficulty;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

/** Partie JSON ("data") de la requête multipart de création d'un cookbook. */
public record CreateCookBookRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
        String title,

        @NotBlank(message = "L'auteur est obligatoire")
        @Size(max = 120, message = "Le nom de l'auteur ne doit pas dépasser 120 caractères")
        String author,

        @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
        String description,

        @NotNull(message = "La catégorie de cuisine est obligatoire")
        Cuisine cuisine,

        @NotNull(message = "Le niveau de difficulté est obligatoire")
        Difficulty difficulty,

        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.00", message = "Le prix ne peut pas être négatif")
        @Digits(integer = 8, fraction = 2, message = "Prix invalide (2 décimales maximum)")
        BigDecimal price,

        @NotNull(message = "La devise est obligatoire")
        Currency currency,

        @Size(max = 10, message = "10 tags maximum")
        Set<@NotBlank @Size(max = 40, message = "Un tag ne doit pas dépasser 40 caractères") String> tags,

        boolean drmProtected
) {}
