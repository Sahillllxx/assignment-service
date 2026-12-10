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
public class AircraftMasterResponse {
    private AircraftRecords aircraftRecords;
    private String created;
    private String source;
    private String version;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AircraftRecords {
        private List<Aircraft> aircraft;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Aircraft {
        private String acType;
        private String owner;
        private String regNo;
        private String serviceEnd;
        private String serviceStart;
        private String zone;
    }
}
