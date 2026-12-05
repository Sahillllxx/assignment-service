package com.indigo.service.persistence;

import com.indigo.design.cor.ChainDecision;
import com.indigo.model.FlightAssignment;
import com.indigo.adapters.context.CrewAssignmentContext;
import com.indigo.adapters.context.RoomActivationContext;
import com.indigo.adapters.context.TimelineContext;
import com.indigo.repository.AssignmentUpsertWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public final class AssignmentPersistenceProcessor {
    private final AssignmentUpsertWriter writer;

    public ChainDecision save(RoomActivationContext context) {
        String flightId = context.requireFlightId();
        if (isInactive(context.getExistingAssignment())) {
            log.info("Skipping desk save for inactive assignment flightId={}", flightId);
            return ChainDecision.STOP;
        }
        context.setSavedAssignment(writer.upsert(flightId, context.getDeskAssignmentDiff().getAssignment(), true, false));
        return ChainDecision.CONTINUE;
    }

    public ChainDecision save(TimelineContext context) {
        String flightId = context.getResolvedFlightId();
        if (isInactive(context.getExistingAssignment())) {
            log.info("Skipping timeline save for inactive assignment flightId={}", flightId);
            return ChainDecision.STOP;
        }
        context.setSavedAssignment(writer.upsert(flightId, context.getDeskAssignmentDiff().getAssignment(), true, false));
        return ChainDecision.CONTINUE;
    }

    public ChainDecision save(CrewAssignmentContext context) {
        String flightId = context.getLookupCriteria().getFlightId();
        FlightAssignment previous = context.getExistingAssignment();
        if (isInactive(previous)) {
            log.info("Skipping crew save for inactive assignment flightId={}", flightId);
            return ChainDecision.STOP;
        }
        context.setSavedAssignment(writer.upsert(flightId, crewUpdate(context, previous), false, true));
        return ChainDecision.CONTINUE;
    }

    private FlightAssignment crewUpdate(CrewAssignmentContext context, FlightAssignment previous) {
        List<String> users = previous == null || previous.getAssignedUserIds() == null
                ? new ArrayList<>() : new ArrayList<>(previous.getAssignedUserIds());
        List<FlightAssignment.AssignmentEntry> entries = previous == null || previous.getAssignments() == null
                ? new ArrayList<>() : new ArrayList<>(previous.getAssignments());
        users.addAll(context.getCrewAssignmentDiff().getAddedUserIds());
        entries.addAll(context.getCrewAssignmentDiff().getAddedAssignments());
        return FlightAssignment.builder().assignedUserIds(users).assignments(entries).build();
    }

    private boolean isInactive(FlightAssignment assignment) {
        return assignment != null && !assignment.isActive();
    }
}
