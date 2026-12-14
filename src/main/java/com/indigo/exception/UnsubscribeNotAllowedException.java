package com.indigo.exception;

public class UnsubscribeNotAllowedException extends RuntimeException {
    public UnsubscribeNotAllowedException(String message) {
        super(message);
    }
}
