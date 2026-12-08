package com.indigo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.indigo.compute.extract.model.DeskAssignmentConfig.StationTerminalSelection;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeskConfigPayload {
    private String deskId;
    private String deskName;
    private String subDepartmentId;
    private String criteriaType;
    private List<String> selectedZones;
    private List<StationTerminalSelection> selectedStations;
    private List<String> selectedTails;
    private List<String> selectedAircraftTypes;
    private List<String> selectedFlightTypes;
}
