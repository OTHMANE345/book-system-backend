package com.book.exception;

import org.springframework.http.HttpStatus;

/** 400 - code OTP incorrect ou expiré. */
public class InvalidOtpException extends BusinessException {
    public InvalidOtpException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
