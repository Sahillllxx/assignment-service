package com.indigo.service;

public class CrewApiException extends RuntimeException {
    public CrewApiException(String message) {
        super(message);
    }

    public CrewApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
