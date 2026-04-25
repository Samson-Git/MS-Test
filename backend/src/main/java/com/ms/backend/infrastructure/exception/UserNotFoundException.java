package com.ms.backend.infrastructure.exception;

/**
 * Exception thrown when a user is not found.
 */
public class UserNotFoundException extends ApplicationException {

    public UserNotFoundException(String userId) {
        super("USER_NOT_FOUND", "User not found: " + userId);
    }

    public UserNotFoundException(String userId, Throwable cause) {
        super("USER_NOT_FOUND", "User not found: " + userId, cause);
    }
}
