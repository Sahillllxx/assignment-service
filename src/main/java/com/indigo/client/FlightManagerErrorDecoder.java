package com.indigo.client;

import com.indigo.service.FlightManagerApiTokenProvider;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import org.springframework.http.HttpStatus;

/**
 * Marks 5xx, 429, 401 and 403 responses as retryable so the configured
 * Retryer repeats the call. A rejected token is dropped first, so the next
 * attempt requests a new one. Every other status, including 404, is decoded
 * normally and not retried.
 */
public final class FlightManagerErrorDecoder implements ErrorDecoder {
    private final ErrorDecoder defaultDecoder = new ErrorDecoder.Default();
    private final FlightManagerApiTokenProvider tokenProvider;

    public FlightManagerErrorDecoder(FlightManagerApiTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        if (isAuthFailure(status)) {
            tokenProvider.invalidateCachedToken();
        }
        if (isAuthFailure(status) || status == HttpStatus.TOO_MANY_REQUESTS.value() || status >= 500) {
            return new RetryableException(status, "Flight manager API returned retryable status " + status,
                    response.request().httpMethod(), (Long) null, response.request());
        }
        return defaultDecoder.decode(methodKey, response);
    }

    private boolean isAuthFailure(int status) {
        return status == HttpStatus.UNAUTHORIZED.value() || status == HttpStatus.FORBIDDEN.value();
    }
}
