package com.indigo.client;

import com.indigo.config.CrewApiProperties;
import com.indigo.exception.CrewApiException;
import com.indigo.model.crew.CrewDataByCrewIdRequest;
import com.indigo.model.crew.CrewDataByCrewIdResponse;
import com.indigo.model.crew.CrewOnFlightRequest;
import com.indigo.model.crew.CrewOnFlightResponse;
import com.indigo.service.CrewApiTokenProvider;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.net.URI;
import java.util.function.Function;

@Service
public class CrewRosterClient {
    public static final String BEARER = "Bearer ";
    private final CrewApiProperties properties;
    private final CrewApiTokenProvider tokenProvider;
    private final CrewRosterFeignClient client;

    public CrewRosterClient(CrewApiProperties properties, CrewApiTokenProvider tokenProvider,
                            CrewRosterFeignClient client) {
        this.properties = properties;
        this.tokenProvider = tokenProvider;
        this.client = client;
    }

    public CrewOnFlightResponse fetchCrewOnFlight(CrewOnFlightRequest request) {
        return post(properties.getCrewOnFlightUrl(), CrewOnFlightResponse.class,
                token -> client.fetchCrewOnFlight(URI.create(properties.getCrewOnFlightUrl()), token,
                        properties.getUserKey(), request));
    }

    public CrewDataByCrewIdResponse fetchCrewDataByCrewId(CrewDataByCrewIdRequest request) {
        return post(properties.getCrewDataByCrewIdUrl(), CrewDataByCrewIdResponse.class,
                token -> client.fetchCrewDataByCrewId(URI.create(properties.getCrewDataByCrewIdUrl()), token,
                        properties.getUserKey(), request));
    }

    private <T> T post(String url, Class<T> responseType, Function<String, T> call) {
        if (!StringUtils.hasText(url) || !StringUtils.hasText(properties.getUserKey())) {
            throw new CrewApiException("Crew API endpoint or user key is not configured");
        }
        String token = BEARER + tokenProvider.getAccessToken();
        try {
            T response = call.apply(token);
            if (response == null) {
                throw new CrewApiException("Crew API returned an empty response for " + responseType.getSimpleName());
            }
            return response;
        } catch (FeignException exception) {
            throw new CrewApiException("Crew API request failed for " + responseType.getSimpleName(), exception);
        }
    }
}
