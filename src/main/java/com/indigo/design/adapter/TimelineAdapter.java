package com.indigo.design.adapter;

import com.indigo.contexts.EventContext;
import com.indigo.model.context.TimelineContext;
import com.indigo.model.event.TimelineUpdateEvent;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public final class TimelineAdapter implements Adapter<TimelineUpdateEvent, EventContext<TimelineContext>> {

    @Override
    public EventContext<TimelineContext> adapt(TimelineUpdateEvent event) {
        Objects.requireNonNull(event, "Timeline event is required");
        TimelineContext context = TimelineContext.builder()
                .flightId(event.getFlightId())
                .updateReason(event.getUpdateReason())
                .aircraftType(event.getAircraftType())
                .build();
        return new EventContext<>(context);
    }
}
