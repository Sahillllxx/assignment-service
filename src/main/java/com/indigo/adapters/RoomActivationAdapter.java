package com.indigo.adapters;

import com.indigo.design.adapter.Adapter;
import com.indigo.design.context.EventContext;
import com.indigo.adapters.context.RoomActivationContext;
import com.indigo.model.event.FlightRoomActivatedEvent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Objects;

@Component
public final class RoomActivationAdapter implements Adapter<FlightRoomActivatedEvent, EventContext<RoomActivationContext>> {
    @Override
    public EventContext<RoomActivationContext> adapt(FlightRoomActivatedEvent event) {
        Objects.requireNonNull(event, "Room activation event is required");
        RoomActivationContext state = getContext(event);
        return new EventContext<>(state);
    }

    private static RoomActivationContext getContext(FlightRoomActivatedEvent event) {
        return RoomActivationContext.builder()
                .id(event.getId())
                .status(event.getStatus())
                .activatedAt(event.getActivatedAt())
                .roomDetail(event.getRoomDetail())
                .assignments(new ArrayList<>())
                .build();
    }
}
