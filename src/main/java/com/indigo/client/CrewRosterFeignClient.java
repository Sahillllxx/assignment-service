package com.indigo.client;

import com.indigo.model.crew.CrewDataByCrewIdRequest;
import com.indigo.model.crew.CrewDataByCrewIdResponse;
import com.indigo.model.crew.CrewOnFlightRequest;
import com.indigo.model.crew.CrewOnFlightResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.net.URI;

// Every call supplies the configured full URL via its URI argument.
@FeignClient(name = "crewRoster", url = "http://localhost", configuration = CrewFeignConfiguration.class)
public interface CrewRosterFeignClient {

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    CrewOnFlightResponse fetchCrewOnFlight(URI endpoint, @RequestHeader("Authorization") String authorization,
                                          @RequestHeader("user_key") String userKey,
                                          @RequestBody CrewOnFlightRequest request);

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    CrewDataByCrewIdResponse fetchCrewDataByCrewId(URI endpoint, @RequestHeader("Authorization") String authorization,
                                                  @RequestHeader("user_key") String userKey,
                                                  @RequestBody CrewDataByCrewIdRequest request);
}
