package com.indigo.workflow.event;

import com.indigo.adapters.CrewAssignmentAdapter;
import com.indigo.adapters.FlightManagerAssignmentAdapter;
import com.indigo.adapters.RoomActivationAdapter;
import com.indigo.adapters.RoomArchiveAdapter;
import com.indigo.adapters.TimelineAdapter;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.adapters.context.CrewAssignmentContext;
import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.adapters.context.RoomActivationContext;
import com.indigo.adapters.context.RoomArchiveContext;
import com.indigo.adapters.context.TimelineContext;
import com.indigo.model.event.FlightRoomActivatedEvent;
import com.indigo.model.event.FlightRoomArchivedEvent;
import com.indigo.model.event.TimelineUpdateEvent;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class EventWorkflowAssembly {

    @Bean
    EventWorkFlowProcessor<FlightRoomActivatedEvent, RoomActivationContext> roomActivateEventProcessor(
            RoomActivationAdapter adapter,
            @Qualifier("roomActivatedChain") ResponsibilityChain<RoomActivationContext> chain) {
        return new EventWorkFlowProcessor<>(adapter, chain);
    }

    @Bean
    EventWorkFlowProcessor<FlightRoomActivatedEvent, CrewAssignmentContext> crewAssignmentEventProcessor(
            CrewAssignmentAdapter adapter,
            @Qualifier("crewAssignmentChain") ResponsibilityChain<CrewAssignmentContext> chain) {
        return new EventWorkFlowProcessor<>(adapter, chain);
    }

    @Bean
    EventWorkFlowProcessor<FlightRoomActivatedEvent, FlightManagerAssignmentContext> flightManagerAssignmentEventProcessor(
            FlightManagerAssignmentAdapter adapter,
            @Qualifier("flightManagerAssignmentChain") ResponsibilityChain<FlightManagerAssignmentContext> chain) {
        return new EventWorkFlowProcessor<>(adapter, chain);
    }

    @Bean
    EventWorkFlowProcessor<FlightRoomArchivedEvent, RoomArchiveContext> roomArchiveEventProcessor(
            RoomArchiveAdapter adapter,
            @Qualifier("roomArchivedChain") ResponsibilityChain<RoomArchiveContext> chain) {
        return new EventWorkFlowProcessor<>(adapter, chain);
    }

    @Bean
    EventWorkFlowProcessor<TimelineUpdateEvent, TimelineContext> timelineEventProcessor(
            TimelineAdapter adapter,
            @Qualifier("timelineChain") ResponsibilityChain<TimelineContext> chain) {
        return new EventWorkFlowProcessor<>(adapter, chain);
    }
}
