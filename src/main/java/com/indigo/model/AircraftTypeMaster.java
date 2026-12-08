package com.indigo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "aircraft_types")
public class AircraftTypeMaster {
    @Id
    private String id;
    private String name;
    private String iata;
    private String icao;
    private String aims;
}
