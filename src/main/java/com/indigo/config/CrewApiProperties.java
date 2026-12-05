package com.indigo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "converse.crew")
public class CrewApiProperties {
    private boolean enabled = true;
    private String tokenUrl;
    private String clientId;
    private String clientSecret;
    private String scope;
    private String crewOnFlightUrl;
    private String crewDataByCrewIdUrl;
    private String userKey;
    private String emailEncryptionKey;
    private int connectTimeoutMillis = 5000;
    private int readTimeoutMillis = 15000;
}
