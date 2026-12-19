package com.book.exception;

import org.springframework.http.HttpStatus;

/** 409 - l'opération n'est pas possible dans l'état actuel de la ressource. */
public class InvalidStateException extends BusinessException {
    public InvalidStateException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
