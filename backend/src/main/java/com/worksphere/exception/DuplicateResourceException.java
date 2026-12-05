package com.worksphere.exception;

/**
 * Thrown when attempting to create or link a resource that violates uniqueness rules (HTTP 409).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
