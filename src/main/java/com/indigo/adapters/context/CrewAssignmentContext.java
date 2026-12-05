package com.indigo.adapters.context;

import com.indigo.model.FlightAssignment;
import com.indigo.model.crew.CrewLookupCriteria;
import com.indigo.model.event.FlightRoomDetails;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
public class CrewAssignmentContext {
    private String id;
    private FlightRoomDetails roomDetail;
    private FlightAssignment existingAssignment;
    private CrewLookupCriteria lookupCriteria;
    private List<String> crewEmails;
    private CrewAssignmentDiff crewAssignmentDiff;
    private FlightAssignment savedAssignment;
    private Boolean cacheSynced;
    private Boolean eventPublishSubmitted;
}
