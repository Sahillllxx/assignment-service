package com.indigo.workflow.event.responsibilites.components;

import com.indigo.design.cor.responsibilities.search.SearchClient;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.mapper.DeskAssignmentMapper;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.DeskAssignmentDiffService;
import com.indigo.service.persistence.AssignmentPersistenceProcessor;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.service.query.FlightRoomLookupService;
import com.indigo.service.cache.TimelineAssignmentCacheClient;
import com.indigo.processor.TimelineAssignmentProcessor;
import com.indigo.processor.TimelineRoomProcessor;
import com.indigo.workflow.validations.event.TimelineValidator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public record TimelineChainComponents(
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
