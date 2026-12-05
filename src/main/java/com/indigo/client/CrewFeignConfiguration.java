package com.indigo.client;

import com.indigo.config.CrewApiProperties;
import feign.Request;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

public class CrewFeignConfiguration {
    @Bean
    Request.Options crewRequestOptions(CrewApiProperties properties) {
        return new Request.Options(properties.getConnectTimeoutMillis(), TimeUnit.MILLISECONDS, properties.getReadTimeoutMillis(), TimeUnit.MILLISECONDS, true);
    }
}
