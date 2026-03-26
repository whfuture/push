package com.future.message.domain.exception;

public class InvalidMessageStateException extends RuntimeException {
    public InvalidMessageStateException(String message) {
        super(message);
    }
}
