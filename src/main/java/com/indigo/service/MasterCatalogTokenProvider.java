package com.indigo.service;

import com.indigo.client.master.MasterCatalogTokenClient;
import com.indigo.config.MasterCatalogApiProperties;
import com.indigo.exception.MasterCatalogApiException;
import com.indigo.model.master.MasterCatalogTokenRequest;
import com.indigo.model.master.MasterCatalogTokenResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MasterCatalogTokenProvider {
    private static final String GRANT_TYPE_VALUE = "client_credentials";

    private final MasterCatalogApiProperties properties;
    private final MasterCatalogTokenClient client;

    public String getAccessToken(String scope) {
        if (!StringUtils.hasText(scope)) {
            throw new MasterCatalogApiException("Master catalog API scope is not configured");
        }
        if (!StringUtils.hasText(properties.getClientId()) || !StringUtils.hasText(properties.getClientSecret())) {
            throw new MasterCatalogApiException("Master catalog API token configuration is incomplete");
        }

        MasterCatalogTokenRequest request = MasterCatalogTokenRequest.builder()
                .clientId(properties.getClientId())
                .clientSecret(properties.getClientSecret())
                .scope(scope)
                .grantType(GRANT_TYPE_VALUE)
                .build();
                
        MasterCatalogTokenResponse response = requestToken(request);
        return response.getAccessToken();
    }

    private MasterCatalogTokenResponse requestToken(MasterCatalogTokenRequest request) {
        MasterCatalogTokenResponse response;
        try {
            response = client.acquireToken(request);
        } catch (FeignException exception) {
            throw new MasterCatalogApiException("Master catalog API token request failed", exception.status(), exception);
        }

        if (Objects.isNull(response) || !StringUtils.hasText(response.getAccessToken())) {
            throw new MasterCatalogApiException("Master catalog API token response is missing an access token");
        }
        return response;
    }
}
