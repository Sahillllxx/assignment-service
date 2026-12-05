package com.indigo.adapters;

import com.indigo.design.adapter.Adapter;
import com.indigo.design.context.EventContext;
import com.indigo.adapters.context.TimelineContext;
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
