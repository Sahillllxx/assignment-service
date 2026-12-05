package com.indigo.adapters;

import com.indigo.design.adapter.Adapter;
import com.indigo.design.context.EventContext;
import com.indigo.adapters.context.CrewAssignmentContext;
import com.indigo.model.event.FlightRoomActivatedEvent;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public final class CrewAssignmentAdapter implements Adapter<FlightRoomActivatedEvent, EventContext<CrewAssignmentContext>> {

    @Override
    public EventContext<CrewAssignmentContext> adapt(FlightRoomActivatedEvent event) {
        Objects.requireNonNull(event, "Room activation event is required");
        CrewAssignmentContext context = CrewAssignmentContext.builder()
                .id(event.getId())
                .roomDetail(event.getRoomDetail())
                .build();
        return new EventContext<>(context);
    }
}
