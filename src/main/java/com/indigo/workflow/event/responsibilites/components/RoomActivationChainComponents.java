package com.indigo.workflow.event.responsibilites.components;

import com.indigo.design.cor.responsibilities.search.SearchClient;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.mapper.DeskAssignmentMapper;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.repository.ReactivationCommand;
import com.indigo.service.cache.AssignmentCacheService;
import com.indigo.service.persistence.AssignmentPersistenceProcessor;
import com.indigo.service.DeskAssignmentDiffService;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.processor.ReactivationProcessor;
import com.indigo.workflow.validations.event.RoomActivationValidator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public record RoomActivationChainComponents(
        RoomActivationValidator validator,
        SearchClient<FlightRoomDetails, List<String>> searchClient,
        DeskAssignmentMapper deskAssignmentMapper,
        FlightAssignmentRepository assignmentRepository,
        ReactivationProcessor reactivationProcessor,
        ReactivationCommand reactivationCommand,
        DeskAssignmentDiffService deskAssignmentDiffService,
        AssignmentPersistenceProcessor assignmentPersistenceProcessor,
        AssignmentCacheService assignmentCacheService,
        AssignmentEventMapper assignmentEventMapper,
        FlightAssignmentPublisher assignmentPublisher
) {
}
