package com.indigo.command;

import com.indigo.adapters.context.RoomActivationContext;
import com.indigo.design.command.ProcessorCommand;
import com.indigo.model.event.FlightRoomActivatedEvent;
import com.indigo.workflow.event.EventWorkFlowProcessor;
import org.springframework.stereotype.Component;

@Component
public final class RoomActivationCommand extends ProcessorCommand<FlightRoomActivatedEvent, RoomActivationContext> {

    public RoomActivationCommand(EventWorkFlowProcessor<FlightRoomActivatedEvent, RoomActivationContext> processor) {
        super(processor);
    }
}
