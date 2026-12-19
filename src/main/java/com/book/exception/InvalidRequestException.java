package com.book.exception;

import org.springframework.http.HttpStatus;

/** 400 - paramètre de requête invalide (tri inconnu, identifiant incohérent...). */
public class InvalidRequestException extends BusinessException {
    public InvalidRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
