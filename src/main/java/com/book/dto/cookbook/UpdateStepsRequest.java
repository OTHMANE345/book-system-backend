package com.book.dto.cookbook;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Remplace l'ensemble des étapes d'un cookbook (création, mise à jour, suppression et réordonnancement). */
public record UpdateStepsRequest(
        @NotNull(message = "La liste des étapes est obligatoire")
        @Size(max = 100, message = "100 étapes maximum")
        List<@Valid StepRequest> steps
) {}
