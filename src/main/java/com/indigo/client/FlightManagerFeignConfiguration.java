package com.indigo.client;

import com.indigo.config.FlightManagerApiProperties;
import com.indigo.service.FlightManagerApiTokenProvider;
import feign.Request;
import feign.RequestInterceptor;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

public class FlightManagerFeignConfiguration {
    static final String AUTHORIZATION = "Authorization";
    static final String USER_KEY = "user_key";
    private static final long RETRY_PERIOD_MILLIS = 500;
    private static final long RETRY_MAX_PERIOD_MILLIS = 2000;
    private static final int MAX_ATTEMPTS = 3;

    @Bean
    Request.Options flightManagerRequestOptions(FlightManagerApiProperties properties) {
        return new Request.Options(properties.getConnectTimeoutMillis(), TimeUnit.MILLISECONDS,
                properties.getReadTimeoutMillis(), TimeUnit.MILLISECONDS, true);
    }

    @Bean
    Retryer flightManagerRetryer() {
        return new Retryer.Default(RETRY_PERIOD_MILLIS, RETRY_MAX_PERIOD_MILLIS, MAX_ATTEMPTS);
    }

    @Bean
    ErrorDecoder flightManagerErrorDecoder(FlightManagerApiTokenProvider tokenProvider) {
        return new FlightManagerErrorDecoder(tokenProvider);
    }

    // Runs before every attempt, so a retry after 401/403 carries a freshly acquired token.
    @Bean
    RequestInterceptor flightManagerAuthInterceptor(FlightManagerApiProperties properties,
                                                    FlightManagerApiTokenProvider tokenProvider) {
        return template -> template
                .removeHeader(AUTHORIZATION)
                .removeHeader(USER_KEY)
                .header(AUTHORIZATION, "Bearer " + tokenProvider.getAccessToken())
                .header(USER_KEY, properties.getUserKey().trim());
    }
}
