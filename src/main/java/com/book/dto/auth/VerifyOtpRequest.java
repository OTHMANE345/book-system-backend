package com.book.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerifyOtpRequest(
        @NotBlank(message = "L'adresse email est requise")
        @Email(message = "Format d'email invalide")
        String email,

        @NotBlank(message = "Le code OTP est requis")
        @Pattern(regexp = "^[0-9]{6}$", message = "Le code OTP doit être composé de 6 chiffres")
        String otpCode
) {}