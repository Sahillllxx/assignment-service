package com.indigo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "converse.master-catalog")
public class MasterCatalogApiProperties {
    private String tokenUrl;
    private String baseUrl;
    private String clientId;
    private String clientSecret;
    private CatalogProperties station;
    private CatalogProperties aircraft;
    private CatalogProperties aircraftType;
    private int connectTimeoutMillis;
    private int readTimeoutMillis;

    @Data
    public static class CatalogProperties {
        private boolean enabled;
        private String scope;
        private String userKey;
    }
}
