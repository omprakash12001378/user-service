package com.hcs.userservice.exception;

/**
 * Custom exception for invalid operations
 */
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }
}

