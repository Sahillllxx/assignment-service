package com.indigo.service;

import com.indigo.adapters.context.DeskAssignmentDiff;
import com.indigo.model.FlightAssignment;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public final class TargetedDeskAssignmentDiffService {
    public DeskAssignmentDiff calculate(String flightId, FlightAssignment existing, String deskId, boolean matches) {
        Set<String> desks = new LinkedHashSet<>(existing == null || existing.getAssignedDeskIds() == null
                ? List.of() : existing.getAssignedDeskIds());
        List<FlightAssignment.AssignmentEntry> entries = new ArrayList<>(
                existing == null || existing.getAssignments() == null ? List.of() : existing.getAssignments());
        boolean manual = entries.stream().anyMatch(entry -> isDesk(entry, deskId, "MANUAL"));
        boolean assigned = desks.contains(deskId);
        boolean add = matches && !assigned && !manual;
        boolean remove = !matches && assigned && !manual;

        if (add) {
            desks.add(deskId);
            if (entries.stream().noneMatch(entry -> isDesk(entry, deskId, "SYSTEM"))) {
                entries.add(FlightAssignment.AssignmentEntry.builder()
                        .assigneeId(deskId).type("DESK").source("SYSTEM")
                        .assignedBy("SYSTEM").assignedAt(Instant.now()).build());
            }
        } else if (remove) {
            desks.remove(deskId);
            entries.removeIf(entry -> isDesk(entry, deskId, "SYSTEM"));
        }

        FlightAssignment updated = FlightAssignment.builder()
                .flightId(flightId)
                .assignedDeskIds(new ArrayList<>(desks))
                .assignments(entries)
                .build();

        return DeskAssignmentDiff.builder()
                .assignment(updated)
                .addedDeskIds(add ? List.of(deskId) : List.of())
                .removedDeskIds(remove ? List.of(deskId) : List.of())
                .finalDeskIds(List.copyOf(desks))
                .hasChanges(add || remove)
                .build();
    }

    private boolean isDesk(FlightAssignment.AssignmentEntry entry, String deskId, String source) {
        return entry != null && deskId.equals(entry.getAssigneeId())
                && "DESK".equals(entry.getType()) && source.equals(entry.getSource());
    }
}
