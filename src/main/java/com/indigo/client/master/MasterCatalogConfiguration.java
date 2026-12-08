package com.indigo.client.master;

import com.indigo.config.MasterCatalogApiProperties;
import feign.Request;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

public class MasterCatalogConfiguration {
    
    @Bean
    Request.Options masterCatalogRequestOptions(MasterCatalogApiProperties properties) {
        return new Request.Options(properties.getConnectTimeoutMillis(), TimeUnit.MILLISECONDS,
                properties.getReadTimeoutMillis(), TimeUnit.MILLISECONDS, true);
    }
}
