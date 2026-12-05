package com.worksphere.exception;

/**
 * Thrown when an authenticated user attempts an operation they lack permission for (HTTP 403).
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
