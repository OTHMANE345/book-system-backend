package com.book.dto.cookbook;

import com.book.model.domain.Cuisine;
import com.book.model.domain.Difficulty;

import java.util.List;
import java.util.UUID;

/** Index compact utilisé par la "Kitchen Intelligence" : un cookbook publié et tous ses ingrédients. */
public record RecipeIngredientsResponse(
        UUID id,
        String title,
        String author,
        String description,
        Cuisine cuisine,
        Difficulty difficulty,
        boolean hasCover,
        int totalMinutes,
        Double ratingAverage,
        int ratingCount,
        List<String> ingredients
) {}
