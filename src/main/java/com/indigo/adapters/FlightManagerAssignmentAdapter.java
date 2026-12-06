package com.indigo.adapters;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.design.adapter.Adapter;
import com.indigo.design.context.EventContext;
import com.indigo.model.event.FlightRoomActivatedEvent;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public final class FlightManagerAssignmentAdapter
        implements Adapter<FlightRoomActivatedEvent, EventContext<FlightManagerAssignmentContext>> {

    @Override
    public EventContext<FlightManagerAssignmentContext> adapt(FlightRoomActivatedEvent event) {
        Objects.requireNonNull(event, "Room activation event is required");
        FlightManagerAssignmentContext context = FlightManagerAssignmentContext.builder()
                .id(event.getId())
                .roomDetail(event.getRoomDetail())
                .build();
        return new EventContext<>(context);
    }
}
