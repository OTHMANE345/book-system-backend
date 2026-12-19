package com.book.exception;

import org.springframework.http.HttpStatus;

/** 409 - un compte existe déjà avec cet email. */
public class EmailAlreadyUsedException extends BusinessException {
    public EmailAlreadyUsedException(String email) {
        super("Cet email est déjà associé à un compte : " + email, HttpStatus.CONFLICT);
    }
}
