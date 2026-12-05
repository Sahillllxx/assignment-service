package com.indigo.workflow.responsibilites;

import com.indigo.design.cor.responsibilities.search.SearchClient;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.mapper.DeskAssignmentMapper;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.repository.ReactivationCommand;
import com.indigo.service.AssignmentCacheService;
import com.indigo.service.AssignmentPersistenceProcessor;
import com.indigo.service.DeskAssignmentDiffService;
import com.indigo.service.FlightAssignmentPublisher;
import com.indigo.service.ReactivationProcessor;
import com.indigo.workflow.validations.RoomActivationValidator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public record RoomActivationDeps(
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
