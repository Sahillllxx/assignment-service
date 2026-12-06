package com.indigo.exception;

public class FlightManagerApiException extends RuntimeException {
    private final int statusCode;

    public FlightManagerApiException(String message) {
        this(message, 0, null);
    }

    public FlightManagerApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
    }

    public FlightManagerApiException(String message, int statusCode, Throwable cause) {
        super(message + " (status=" + statusCode + ")", cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
