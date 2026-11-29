package com.indigo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "flight_rooms")
public class FlightRoomDocument {

    @Id
    private String id;

    private String legId;
    private String status;
    private String phase;
    private String stage;
    private String roomStatus;

    private String carrier;
    private String dateOfOrigin;
    private Integer flightNumber;
    private String suffix;
    private Integer seqNumber;
    private String startStation;
    private String endStation;
    private String scheduledStartTime;
    private String scheduledEndTime;
    private String startTerminal;
    private String endTerminal;
    private String operationalStatus;
    private String flightStatus;
    private String flightType;
    private String diversionCode;
    private String plannedaircraftTypeIndigo;
    private String assignedAircraftTypeIndigo;
    private String assignedAircraftTypeIATA;
    private String aircraftRegistration;
    private String aircraftType;
    private String effectiveArrivalStation;
    private String effectiveArrivalTerminal;

    private String criticalityBand;
    private Integer criticalityScore;
    private Instant createdAt;
    private Instant updatedAt;
}
