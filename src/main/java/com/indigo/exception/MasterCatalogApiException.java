package com.indigo.exception;

public class MasterCatalogApiException extends RuntimeException {
    private final int statusCode;

    public MasterCatalogApiException(String message) {
        this(message, 0, null);
    }

    public MasterCatalogApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
    }

    public MasterCatalogApiException(String message, int statusCode, Throwable cause) {
        super(message + " (status=" + statusCode + ")", cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
