package com.indigo.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.net.URI;

// Every call supplies the configured full URL via its URI argument.
@FeignClient(name = "flightManagerToken", url = "http://localhost", configuration = FlightManagerTokenFeignConfiguration.class)
public interface FlightManagerTokenFeignClient {

    @GetMapping
    JsonNode acquireToken(URI endpoint, @RequestHeader("user_key") String userKey);
}
