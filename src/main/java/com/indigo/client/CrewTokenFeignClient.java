package com.indigo.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.net.URI;

// Every call supplies the configured full URL via its URI argument.
@FeignClient(name = "crewToken", url = "http://localhost", configuration = CrewFeignConfiguration.class)
public interface CrewTokenFeignClient {

    @PostMapping(consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    JsonNode acquireToken(URI endpoint, @RequestBody MultiValueMap<String, String> form);
}
