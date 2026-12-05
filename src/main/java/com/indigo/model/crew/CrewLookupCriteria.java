package com.indigo.model.crew;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class CrewLookupCriteria {
    private final String flightId;
    private final Integer flightNumber;
    private final String startStation;
    private final String endStation;
    private final LocalDate dateOfOrigin;

}
