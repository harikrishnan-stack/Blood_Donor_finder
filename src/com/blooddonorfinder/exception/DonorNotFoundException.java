package com.blooddonorfinder.exception;

/**
 * Custom checked exception thrown when a requested donor or request record cannot be located.
 */
public class DonorNotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    public DonorNotFoundException(String message) {
        super(message);
    }
}
