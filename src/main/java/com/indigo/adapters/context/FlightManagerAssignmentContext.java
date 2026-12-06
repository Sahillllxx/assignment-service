package com.indigo.adapters.context;

import com.indigo.model.FlightAssignment;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.model.flightmanager.FlightManagerLookupCriteria;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class FlightManagerAssignmentContext {
    private String id;
    private FlightRoomDetails roomDetail;
    private FlightAssignment existingAssignment;
    private FlightManagerLookupCriteria lookupCriteria;
    private String flightManagerEmail;
    private FlightManagerAssignmentDiff flightManagerAssignmentDiff;
    private FlightAssignment savedAssignment;
    private Boolean cacheSynced;
    private Boolean eventPublishSubmitted;
}
