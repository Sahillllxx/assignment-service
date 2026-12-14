package com.indigo.mapper;

import com.indigo.model.FlightAssignment;
import com.indigo.adapters.context.DeskAssignmentDiff;
import com.indigo.adapters.context.CrewAssignmentContext;
import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.adapters.context.RoomActivationContext;
import com.indigo.adapters.context.TimelineContext;
import com.indigo.model.event.AssignmentEventType;
import com.indigo.model.event.AssignmentUpdateReason;
import com.indigo.model.event.FlightRoomAssignedEvent;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Component
public final class AssignmentEventMapper {

    public FlightRoomAssignedEvent mapDeskConfigUpdate(FlightAssignment assignment, DeskAssignmentDiff diff) {
        return mapDeskConfigChange(assignment, diff, AssignmentUpdateReason.DESK_CONFIG_UPDATED);
    }

    public FlightRoomAssignedEvent mapDeskConfigChange(FlightAssignment assignment, DeskAssignmentDiff diff,
                                                       AssignmentUpdateReason reason) {
        Objects.requireNonNull(assignment, "Saved assignment is required");
        Objects.requireNonNull(diff, "Desk assignment diff is required");
        Objects.requireNonNull(reason, "Update reason is required");
        return FlightRoomAssignedEvent.builder()
                .eventType(AssignmentEventType.ASSIGNMENT_CHANGED)
                .updateReason(reason)
                .flightId(assignment.getFlightId())
                .addedDeskIds(diff.getAddedDeskIds())
                .removedDeskIds(diff.getRemovedDeskIds())
                .assignedDeskIds(assignment.getAssignedDeskIds())
                .assignedUserIds(assignment.getAssignedUserIds())
                .removedUserIds(List.of())
                .timestamp(Instant.now())
                .build();
    }

    public FlightRoomAssignedEvent map(CrewAssignmentContext context) {
        Objects.requireNonNull(context, "Crew assignment context is required");
        return userAssignmentEvent(context.getSavedAssignment(), AssignmentUpdateReason.CREW_ASSIGNED);
    }

    public FlightRoomAssignedEvent map(FlightManagerAssignmentContext context) {
        Objects.requireNonNull(context, "Flight manager assignment context is required");
        return userAssignmentEvent(context.getSavedAssignment(), AssignmentUpdateReason.FLIGHT_MANAGER_ASSIGNED);
    }

    private FlightRoomAssignedEvent userAssignmentEvent(FlightAssignment savedAssignment, AssignmentUpdateReason reason) {
        FlightAssignment assignment = Objects.requireNonNull(savedAssignment, "Saved assignment is required");
        return FlightRoomAssignedEvent.builder()
                .eventType(AssignmentEventType.ASSIGNMENT_CHANGED)
                .updateReason(reason)
                .flightId(assignment.getFlightId())
                .addedDeskIds(List.of())
                .removedDeskIds(List.of())
                .assignedDeskIds(assignment.getAssignedDeskIds())
                .assignedUserIds(assignment.getAssignedUserIds())
                .removedUserIds(List.of())
                .timestamp(Instant.now())
                .build();
    }

    public FlightRoomAssignedEvent map(RoomActivationContext context) {
        Objects.requireNonNull(context, "Room activation context is required");
        FlightAssignment assignment = Objects.requireNonNull(context.getSavedAssignment(), "Saved assignment is required");
        DeskAssignmentDiff diff = Objects.requireNonNull(context.getDeskAssignmentDiff(), "Desk assignment diff is required");
        return FlightRoomAssignedEvent.builder()
                .eventType(AssignmentEventType.ASSIGNMENT_CHANGED)
                .updateReason(context.isWasReactivated()
                        ? AssignmentUpdateReason.ROOM_REACTIVATED : AssignmentUpdateReason.ACTIVE_ROOM)
                .flightId(assignment.getFlightId())
                .addedDeskIds(diff.getAddedDeskIds())
                .removedDeskIds(diff.getRemovedDeskIds())
                .assignedDeskIds(assignment.getAssignedDeskIds())
                .assignedUserIds(assignment.getAssignedUserIds())
                .removedUserIds(List.of())
                .timestamp(Instant.now())
                .build();
    }

    public FlightRoomAssignedEvent map(TimelineContext context) {
        Objects.requireNonNull(context, "Timeline context is required");
        FlightAssignment assignment = Objects.requireNonNull(context.getSavedAssignment(), "Saved assignment is required");
        DeskAssignmentDiff diff = Objects.requireNonNull(context.getDeskAssignmentDiff(), "Desk assignment diff is required");
        AssignmentUpdateReason reason = Objects.requireNonNull(context.getUpdateReason(), "Timeline update reason is required");
        if (reason != AssignmentUpdateReason.REGISTRATION_CHANGE && reason != AssignmentUpdateReason.TERMINAL_CHANGE) {
            throw new IllegalArgumentException("Invalid timeline update reason: " + reason);
        }
        return FlightRoomAssignedEvent.builder()
                .eventType(AssignmentEventType.ASSIGNMENT_CHANGED)
                .updateReason(reason)
                .flightId(assignment.getFlightId())
                .addedDeskIds(diff.getAddedDeskIds())
                .removedDeskIds(diff.getRemovedDeskIds())
                .assignedDeskIds(assignment.getAssignedDeskIds())
                .assignedUserIds(assignment.getAssignedUserIds())
                .removedUserIds(List.of())
                .timestamp(Instant.now())
                .build();
    }

    public FlightRoomAssignedEvent mapSubscriptionChange(FlightAssignment assignment,
                                                         AssignmentUpdateReason reason,
                                                         List<String> addedDeskIds,
                                                         List<String> removedDeskIds,
                                                         List<String> removedUserIds) {
        Objects.requireNonNull(assignment, "Saved assignment is required");
        Objects.requireNonNull(reason, "Update reason is required");
        return FlightRoomAssignedEvent.builder()
                .eventType(AssignmentEventType.ASSIGNMENT_CHANGED)
                .updateReason(reason)
                .flightId(assignment.getFlightId())
                .addedDeskIds(addedDeskIds != null ? addedDeskIds : List.of())
                .removedDeskIds(removedDeskIds != null ? removedDeskIds : List.of())
                .assignedDeskIds(assignment.getAssignedDeskIds() != null ? assignment.getAssignedDeskIds() : List.of())
                .assignedUserIds(assignment.getAssignedUserIds() != null ? assignment.getAssignedUserIds() : List.of())
                .removedUserIds(removedUserIds != null ? removedUserIds : List.of())
                .timestamp(Instant.now())
                .build();
    }
}
