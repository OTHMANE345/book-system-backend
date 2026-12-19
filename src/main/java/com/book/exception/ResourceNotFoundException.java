package com.book.exception;

import org.springframework.http.HttpStatus;

/** 404 - la ressource demandée n'existe pas. */
public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
