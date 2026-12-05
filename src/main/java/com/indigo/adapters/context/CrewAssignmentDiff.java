package com.indigo.adapters.context;

import com.indigo.model.FlightAssignment;
import lombok.Value;

import java.util.List;

@Value
public class CrewAssignmentDiff {
    List<String> addedUserIds;
    List<FlightAssignment.AssignmentEntry> addedAssignments;

    public boolean hasChanges() {
        return !addedUserIds.isEmpty();
    }
}
