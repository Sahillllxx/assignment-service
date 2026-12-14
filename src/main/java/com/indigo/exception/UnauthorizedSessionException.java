package com.indigo.exception;

public class UnauthorizedSessionException extends RuntimeException {
    public UnauthorizedSessionException(String message) {
        super(message);
    }
}
