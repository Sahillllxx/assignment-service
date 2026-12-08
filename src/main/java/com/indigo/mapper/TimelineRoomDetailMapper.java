package com.indigo.mapper;

import com.indigo.model.FlightRoomDocument;
import com.indigo.adapters.context.TimelineContext;
import com.indigo.model.event.AssignmentUpdateReason;
import com.indigo.model.event.FlightRoomDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Component
public final class TimelineRoomDetailMapper {

    public FlightRoomDetails map(TimelineContext context) {
        Objects.requireNonNull(context, "Timeline context is required");
        FlightRoomDocument room = Objects.requireNonNull(context.getRoomDocument(), "Flight room is required");
        String aircraftType = room.getAircraftType();
        if (context.getUpdateReason() == AssignmentUpdateReason.REGISTRATION_CHANGE
                && StringUtils.hasText(context.getAircraftType())) {
            aircraftType = context.getAircraftType().trim();
        }
        return map(room, context.getResolvedFlightId(), aircraftType);
    }

    public FlightRoomDetails map(FlightRoomDocument room, String flightId) {
        return map(room, flightId, room.getAircraftType());
    }

    private FlightRoomDetails map(FlightRoomDocument room, String flightId, String aircraftType) {
        return FlightRoomDetails.builder()
                .id(Objects.requireNonNull(flightId, "Resolved flight ID is required"))
                .legId(room.getLegId())
                .carrier(room.getCarrier())
                .dateOfOrigin(room.getDateOfOrigin())
                .flightNumber(room.getFlightNumber())
                .startStation(room.getStartStation())
                .endStation(room.getEndStation())
                .startTerminal(room.getStartTerminal())
                .endTerminal(room.getEndTerminal())
                .operationalStatus(room.getOperationalStatus())
                .flightStatus(room.getFlightStatus())
                .flightType(room.getFlightType())
                .plannedaircraftTypeIndigo(room.getPlannedaircraftTypeIndigo())
                .assignedAircraftTypeIndigo(room.getAssignedAircraftTypeIndigo())
                .assignedAircraftTypeIATA(room.getAssignedAircraftTypeIATA())
                .aircraftRegistration(room.getAircraftRegistration())
                .aircraftType(aircraftType)
                .effectiveArrivalStation(room.getEffectiveArrivalStation())
                .effectiveArrivalTerminal(room.getEffectiveArrivalTerminal())
                .build();
    }
}
