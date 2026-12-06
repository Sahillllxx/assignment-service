package com.indigo.model.flightmanager;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class FlightManagerLookupCriteria {
    private final String flightId;
    private final Integer flightNumber;
    private final String startStation;
    private final String endStation;
    private final LocalDate dateOfOrigin;
}
