package com.indigo.client;

import com.indigo.config.FlightManagerApiProperties;
import feign.Request;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

// Token calls are not retried; the allocation call retries and fetches a fresh token per attempt.
public class FlightManagerTokenFeignConfiguration {
    @Bean
    Request.Options flightManagerTokenRequestOptions(FlightManagerApiProperties properties) {
        return new Request.Options(properties.getConnectTimeoutMillis(), TimeUnit.MILLISECONDS,
                properties.getReadTimeoutMillis(), TimeUnit.MILLISECONDS, true);
    }
}
