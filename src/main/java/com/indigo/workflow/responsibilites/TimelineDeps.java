package com.indigo.workflow.responsibilites;

import com.indigo.design.cor.responsibilities.search.SearchClient;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.mapper.DeskAssignmentMapper;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.DeskAssignmentDiffService;
import com.indigo.service.AssignmentPersistenceProcessor;
import com.indigo.service.FlightAssignmentPublisher;
import com.indigo.service.FlightRoomLookupService;
import com.indigo.service.TimelineAssignmentCacheClient;
import com.indigo.service.TimelineAssignmentProcessor;
import com.indigo.service.TimelineRoomProcessor;
import com.indigo.workflow.validations.TimelineValidator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public record TimelineDeps(
        TimelineValidator validator,
        FlightRoomLookupService lookupService,
        TimelineRoomProcessor roomProcessor,
        FlightAssignmentRepository assignmentRepository,
        TimelineAssignmentProcessor assignmentProcessor,
        SearchClient<FlightRoomDetails, List<String>> searchClient,
        DeskAssignmentMapper deskAssignmentMapper,
        DeskAssignmentDiffService deskAssignmentDiffService,
        AssignmentPersistenceProcessor assignmentPersistenceProcessor,
        TimelineAssignmentCacheClient cacheClient,
        AssignmentEventMapper eventMapper,
        FlightAssignmentPublisher publisher
) {
}
