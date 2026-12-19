package com.book.exception;

import org.springframework.http.HttpStatus;

/** 409 - le compte est déjà activé. */
public class AccountAlreadyVerifiedException extends BusinessException {
    public AccountAlreadyVerifiedException() {
        super("Ce compte est déjà activé.", HttpStatus.CONFLICT);
    }
}
