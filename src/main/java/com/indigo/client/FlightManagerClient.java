package com.indigo.client;

import com.indigo.config.FlightManagerApiProperties;
import com.indigo.exception.FlightManagerApiException;
import com.indigo.model.flightmanager.AllocatedFlightManagerResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.time.LocalDate;

/**
 * Retries (5xx, 429, 401/403, network errors) are handled by the Feign
 * Retryer configured in FlightManagerFeignConfiguration.
 */
@Service
@RequiredArgsConstructor
public class FlightManagerClient {
    private final FlightManagerApiProperties properties;
    private final FlightManagerFeignClient client;

    /**
     * @return the allocation, or null when the API reports 404 for the flight.
     */
    public AllocatedFlightManagerResponse fetchAllocatedFlightManager(LocalDate dateOfOrigin, String startStation,
                                                                      String endStation, Integer flightNumber) {
        if (!StringUtils.hasText(properties.getBaseUrl()) || !StringUtils.hasText(properties.getUserKey())) {
            throw new FlightManagerApiException("Flight manager API base URL or user key is not configured");
        }
        try {
            return client.fetchAllocatedFlightManager(URI.create(properties.getBaseUrl()),
                    dateOfOrigin.toString(), startStation, endStation, flightNumber);
        } catch (FeignException.NotFound exception) {
            return null;
        } catch (FeignException exception) {
            throw new FlightManagerApiException("Flight manager API request failed", exception.status(), exception);
        }
    }
}
