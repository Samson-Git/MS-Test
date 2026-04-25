package com.ms.backend.infrastructure.exception;

/**
 * Base application exception.
 * All custom exceptions should extend this class.
 */
public class ApplicationException extends RuntimeException {

    private final String errorCode;

    public ApplicationException(String message) {
        super(message);
        this.errorCode = "APPLICATION_ERROR";
    }

    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "APPLICATION_ERROR";
    }

    public ApplicationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ApplicationException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
