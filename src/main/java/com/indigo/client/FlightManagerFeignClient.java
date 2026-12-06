package com.indigo.client;

import com.indigo.model.flightmanager.AllocatedFlightManagerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.URI;

// Every call supplies the configured base URL via its URI argument; auth headers come from the interceptor.
@FeignClient(name = "flightManager", url = "http://localhost", configuration = FlightManagerFeignConfiguration.class)
public interface FlightManagerFeignClient {

    @GetMapping("/FlightAllocation/AllocatedFlightManager/{dateOfOrigin}/{startStation}/{endStation}/{flightNumber}")
    AllocatedFlightManagerResponse fetchAllocatedFlightManager(URI baseUrl,
                                                               @PathVariable("dateOfOrigin") String dateOfOrigin,
                                                               @PathVariable("startStation") String startStation,
                                                               @PathVariable("endStation") String endStation,
                                                               @PathVariable("flightNumber") Integer flightNumber);
}
