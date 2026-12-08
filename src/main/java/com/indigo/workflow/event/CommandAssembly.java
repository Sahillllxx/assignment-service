package com.indigo.workflow.event;

import com.indigo.command.CrewAssignmentCommand;
import com.indigo.command.FlightManagerCommand;
import com.indigo.command.RoomActivationCommand;
import com.indigo.design.command.CommandInvoker;
import com.indigo.model.event.FlightRoomActivatedEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class CommandAssembly {

    @Bean
    CommandInvoker<FlightRoomActivatedEvent> roomActiveCommandInvoker(RoomActivationCommand roomActivation,
                                                                      CrewAssignmentCommand crewAssignment,
                                                                      FlightManagerCommand flightManagerAssignment) {
        return new CommandInvoker<>(List.of(roomActivation, crewAssignment, flightManagerAssignment));
    }
}
