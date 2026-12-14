package com.indigo.exception;

public class FlightSubscriptionNotFoundException extends RuntimeException {
    public FlightSubscriptionNotFoundException(String message) {
        super(message);
    }
}
