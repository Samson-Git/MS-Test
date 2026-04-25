package com.ms.backend.infrastructure.exception;

/**
 * Exception thrown when authentication fails.
 */
public class AuthenticationException extends ApplicationException {

    public AuthenticationException(String message) {
        super("AUTHENTICATION_FAILED", message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super("AUTHENTICATION_FAILED", message, cause);
    }
}
