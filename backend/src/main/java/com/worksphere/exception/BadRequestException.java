package com.worksphere.exception;

/**
 * Thrown when business validation rules fail (HTTP 400).
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
