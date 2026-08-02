package com.hireflow.exception;

/**
 * Thrown for invalid input (duplicate email, missing photo, bad file type, etc.).
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
