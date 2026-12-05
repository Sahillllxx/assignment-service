package com.indigo.model.crew;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for the AIMS crewOnFlight API. The wire format uses abbreviated
 * field names, which are mapped explicitly here.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrewOnFlightRequest {

    private String startDateTime;
    private String endDateTime;

    @JsonProperty("fltnbr")
    private Integer flightNumber;

    @JsonProperty("dep")
    private String departureStation;

    @JsonProperty("arr")
    private String arrivalStation;
}
