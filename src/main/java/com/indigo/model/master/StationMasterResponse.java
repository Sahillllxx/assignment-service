package com.indigo.model.master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class StationMasterResponse {
    private Boolean dataAvailable;
    private List<Station> stationList;
    private String errorMessage;
    private Integer currentPage;
    private Integer currentPageElements;
    private Integer totalPages;
    private Integer totalPagesElements;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Station {
        private String id;
        private String name;
        private String iata;
        private String icao;
        private String country;
        private String stationName;
        private String stateCode;
        private List<TerminalMaster> terminalMasterId;
        private String category;
        private String countryCode;
        private Boolean isActive;
        private String timeZoneOffset;
        private String airportType;
        private Boolean isDeleted;
        private Double stationLatitude;
        private Double stationLongitude;
        private String createdOn;
        private String createdBy;
        private String updatedOn;
        private String updatedBy;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TerminalMaster {
        private String terminalName;
        private Boolean isActive;
    }
}
