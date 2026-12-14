package com.indigo.exception.handler;

import com.indigo.dto.CommonResponse;
import com.indigo.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UnauthorizedSessionException.class)
    public ResponseEntity<CommonResponse<Void>> handleUnauthorized(UnauthorizedSessionException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(CommonResponse.error(exception.getMessage()));
    }

    @ExceptionHandler(AlreadySubscribedException.class)
    public ResponseEntity<CommonResponse<Void>> handleAlreadySubscribed(AlreadySubscribedException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(CommonResponse.error(exception.getMessage()));
    }

    @ExceptionHandler(UnsubscribeNotAllowedException.class)
    public ResponseEntity<CommonResponse<Void>> handleUnsubscribeNotAllowed(UnsubscribeNotAllowedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(CommonResponse.error(exception.getMessage()));
    }

    @ExceptionHandler(FlightSubscriptionNotFoundException.class)
    public ResponseEntity<CommonResponse<Void>> handleNotFound(FlightSubscriptionNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(CommonResponse.error(exception.getMessage()));
    }

    @ExceptionHandler({
            InvalidSubscriptionRequestException.class,
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<CommonResponse<Void>> handleBadRequest(Exception exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(CommonResponse.error(exception.getMessage()));
    }

    @ExceptionHandler({
            MasterCatalogApiException.class,
            CrewApiException.class,
            FlightManagerApiException.class
    })
    public ResponseEntity<CommonResponse<Void>> handleUpstreamError(RuntimeException exception) {
        log.error("Upstream service error: {}", exception.getMessage(), exception);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(CommonResponse.error(exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponse<Void>> handleUnexpected(Exception exception) {
        log.error("Unhandled exception in controller", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CommonResponse.error("Internal server error"));
    }
}
