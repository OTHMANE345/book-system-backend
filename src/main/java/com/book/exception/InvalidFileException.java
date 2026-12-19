package com.book.exception;

import org.springframework.http.HttpStatus;

/** 400 - fichier absent, trop volumineux ou d'un type non autorisé. */
public class InvalidFileException extends BusinessException {
    public InvalidFileException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
