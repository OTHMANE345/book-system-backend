package com.book.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Exception métier de base : chaque sous-classe porte son propre code HTTP.
 * Elle est traduite en StandardResponse par {@link GlobalExceptionHandler}.
 */
@Getter
public abstract class BusinessException extends RuntimeException {

    private final HttpStatus status;

    protected BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
