package com.delulufoods.auth.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception for all auth-service business errors.
 * Carries an HTTP status so the global handler can respond correctly.
 */
public class AuthException extends RuntimeException {

    private final HttpStatus status;

    public AuthException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
