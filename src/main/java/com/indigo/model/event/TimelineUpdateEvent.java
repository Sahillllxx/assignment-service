package com.indigo.model.event;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TimelineUpdateEvent {
    private final String flightId;
    private final AssignmentUpdateReason updateReason;
    private final String aircraftType;
}
