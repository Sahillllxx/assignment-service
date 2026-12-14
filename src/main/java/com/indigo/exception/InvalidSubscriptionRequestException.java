package com.indigo.exception;

public class InvalidSubscriptionRequestException extends RuntimeException {
    public InvalidSubscriptionRequestException(String message) {
        super(message);
    }
}
