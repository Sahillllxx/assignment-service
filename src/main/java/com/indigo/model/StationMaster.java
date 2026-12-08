package com.indigo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "station_master")
public class StationMaster {
    @Id
    private String id;
    private String stationName;
    private String iata;
    private String icao;
    private String country;
    private String airportType;
    private Boolean isActive;
    private List<Terminal> terminalMasterId;
    private Instant lastSyncedOn;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Terminal {
        private String terminalName;
        private Boolean isActive;
    }
}
