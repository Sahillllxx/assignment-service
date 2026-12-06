package com.indigo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "converse.flight-manager")
public class FlightManagerApiProperties {
    private boolean enabled = true;
    private String tokenUrl;
    private String userKey;
    private String baseUrl;
    private int connectTimeoutMillis = 5000;
    private int readTimeoutMillis = 15000;
}
