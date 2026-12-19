package com.book.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "L'adresse email est requise")
        @Email(message = "Format d'email invalide")
        String email,

        @NotBlank(message = "Le mot de passe est requis")
        String password
) {}