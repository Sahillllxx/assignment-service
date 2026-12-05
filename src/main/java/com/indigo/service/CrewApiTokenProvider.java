package com.indigo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.indigo.client.CrewTokenFeignClient;
import com.indigo.config.CrewApiProperties;
import com.indigo.exception.CrewApiException;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

@Service
public class CrewApiTokenProvider {
    private static final Duration EXPIRY_SKEW = Duration.ofSeconds(60);
    private final CrewApiProperties properties;
    private final CrewTokenFeignClient client;
    private String cachedToken;
    private Instant expiresAt = Instant.MIN;

    public CrewApiTokenProvider(CrewApiProperties properties, CrewTokenFeignClient client) {
        this.properties = properties;
        this.client = client;
    }

    public synchronized String getAccessToken() {
        if (cachedToken != null && Instant.now().isBefore(expiresAt)) {
            return cachedToken;
        }
        if (!StringUtils.hasText(properties.getTokenUrl()) ||
                !StringUtils.hasText(properties.getClientId())
                || !StringUtils.hasText(properties.getClientSecret()) ||
                !StringUtils.hasText(properties.getScope())) {

            throw new CrewApiException("Crew API token configuration is incomplete");
        }
        MultiValueMap<String, String> form = createForm();
        JsonNode response;
        response = getToken(form);
        cachedToken = response.path("access_token").asText();
        expiresAt = Instant.now().plusSeconds(response.path("expires_in").asLong(3600)).minus(EXPIRY_SKEW);
        return cachedToken;
    }

    private JsonNode getToken(MultiValueMap<String, String> form) {
        JsonNode response;
        try {
            response = client.acquireToken(URI.create(properties.getTokenUrl()), form);
        } catch (FeignException exception) {
            throw new CrewApiException("Crew API token request failed", exception);
        }

        if (Objects.isNull(response) || !StringUtils.hasText(response.path("access_token").asText(null))) {
            throw new CrewApiException("Crew API token response is missing an access token");
        }
        return response;
    }

    private MultiValueMap<String, String> createForm() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());
        form.add("scope", properties.getScope());
        form.add("grant_type", "client_credentials");
        return form;
    }
}
