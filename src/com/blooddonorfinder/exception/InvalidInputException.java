package com.blooddonorfinder.exception;

/**
 * Custom checked exception thrown when user-supplied input fails validation rules.
 */
public class InvalidInputException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
