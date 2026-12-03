package com.indigo.mapper;

import com.indigo.model.event.AssignmentUpdateReason;
import com.indigo.model.event.TimelineEventPayload;
import com.indigo.model.event.TimelineUpdateEvent;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

@Component
public final class TimelineEventMapper {

    public static final String EQUIPMENT_EVENT = "EquipmentEvent";
    public static final String TERMINAL_EVENT = "TerminalEvent";

    public Optional<TimelineUpdateEvent> map(String eventType, TimelineEventPayload payload) {
        if (eventType.contains(EQUIPMENT_EVENT)) {
            return Optional.of(buildEvent(payload, AssignmentUpdateReason.REGISTRATION_CHANGE, aircraftType(payload)));
        }
        if (eventType.contains(TERMINAL_EVENT)) {
            return Optional.of(buildEvent(payload, AssignmentUpdateReason.TERMINAL_CHANGE, null));
        }
        return Optional.empty();
    }

    private TimelineUpdateEvent buildEvent(TimelineEventPayload payload, AssignmentUpdateReason reason,
                                           String aircraftType) {
        return TimelineUpdateEvent.builder()
                .flightId(payload.getId())
                .updateReason(reason)
                .aircraftType(aircraftType)
                .build();
    }

    private String aircraftType(TimelineEventPayload payload) {
        if (Objects.isNull(payload.getCurrent()) || Objects.isNull(payload.getCurrent().getAircraft())) {
            return null;
        }
        String type = payload.getCurrent().getAircraft().getType();
        return type == null || type.isBlank() ? null : type.trim();
    }
}
