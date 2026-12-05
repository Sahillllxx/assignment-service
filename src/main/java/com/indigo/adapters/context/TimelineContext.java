package com.indigo.adapters.context;

import com.indigo.model.event.AssignmentUpdateReason;
import com.indigo.model.FlightRoomDocument;
import com.indigo.model.FlightAssignment;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.model.event.AssignmentEntry;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
public class TimelineContext {
    private String flightId;
    private AssignmentUpdateReason updateReason;
    private String aircraftType;
    private FlightRoomDocument roomDocument;
    private String resolvedFlightId;
    private FlightAssignment existingAssignment;
    private FlightRoomDetails roomDetail;
    private List<String> assignedDeskIds;
    private List<AssignmentEntry> assignments;
    private DeskAssignmentDiff deskAssignmentDiff;
    private FlightAssignment savedAssignment;
    private Boolean cacheSynced;
    private Boolean eventPublishSubmitted;
}
