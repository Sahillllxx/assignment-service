package com.indigo.command;

import com.indigo.adapters.context.CrewAssignmentContext;
import com.indigo.design.command.ProcessorCommand;
import com.indigo.model.event.FlightRoomActivatedEvent;
import com.indigo.workflow.event.EventWorkFlowProcessor;
import org.springframework.stereotype.Component;

@Component
public final class CrewAssignmentCommand extends ProcessorCommand<FlightRoomActivatedEvent, CrewAssignmentContext> {

    public CrewAssignmentCommand(EventWorkFlowProcessor<FlightRoomActivatedEvent, CrewAssignmentContext> processor) {
        super(processor);
    }
}
