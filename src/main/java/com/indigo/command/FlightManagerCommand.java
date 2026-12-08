package com.indigo.command;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.design.command.ProcessorCommand;
import com.indigo.model.event.FlightRoomActivatedEvent;
import com.indigo.workflow.event.EventWorkFlowProcessor;
import org.springframework.stereotype.Component;

@Component
public final class FlightManagerCommand extends ProcessorCommand<FlightRoomActivatedEvent, FlightManagerAssignmentContext> {

    public FlightManagerCommand(EventWorkFlowProcessor<FlightRoomActivatedEvent, FlightManagerAssignmentContext> processor) {
        super(processor);
    }
}
