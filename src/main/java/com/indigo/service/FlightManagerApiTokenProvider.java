package com.indigo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.indigo.client.FlightManagerTokenFeignClient;
import com.indigo.config.FlightManagerApiProperties;
import com.indigo.exception.FlightManagerApiException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FlightManagerApiTokenProvider {
    private static final Duration EXPIRY_SKEW = Duration.ofSeconds(60);
    private static final long DEFAULT_EXPIRES_IN_SECONDS = 3600L;

    private final FlightManagerApiProperties properties;
    private final FlightManagerTokenFeignClient client;
    private String cachedToken;
    private Instant expiresAt = Instant.MIN;

    public synchronized String getAccessToken() {
        if (cachedToken != null && Instant.now().isBefore(expiresAt)) {
            return cachedToken;
        }
        if (!StringUtils.hasText(properties.getTokenUrl()) || !StringUtils.hasText(properties.getUserKey())) {
            throw new FlightManagerApiException("Flight manager API token configuration is incomplete");
        }
        JsonNode response = requestToken();
        if (!response.path("success").asBoolean(true)) {
            throw new FlightManagerApiException("Flight manager token endpoint reported success=false");
        }
        String token = response.path("token").asText(null);
        if (!StringUtils.hasText(token)) {
            throw new FlightManagerApiException("Flight manager token response is missing a token");
        }
        cachedToken = token;
        expiresAt = Instant.now().plusSeconds(DEFAULT_EXPIRES_IN_SECONDS).minus(EXPIRY_SKEW);
        return cachedToken;
    }

    // Used when the API rejects a token before its recorded expiry.
    public synchronized void invalidateCachedToken() {
        cachedToken = null;
        expiresAt = Instant.MIN;
    }

    private JsonNode requestToken() {
        JsonNode response;
        try {
            response = client.acquireToken(URI.create(properties.getTokenUrl()), properties.getUserKey().trim());
        } catch (FeignException exception) {
            throw new FlightManagerApiException("Flight manager API token request failed", exception.status(), exception);
        }
        if (Objects.isNull(response)) {
            throw new FlightManagerApiException("Flight manager token response is empty");
        }
        return response;
    }
}
