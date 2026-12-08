package com.indigo.workflow.event.responsibilites.components;

import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.persistence.AssignmentPersistenceProcessor;
import com.indigo.service.cache.CrewAssignmentCacheClient;
import com.indigo.service.CrewAssignmentDiffService;
import com.indigo.processor.CrewAssignmentProcessor;
import com.indigo.processor.CrewLookupCriteriaProcessor;
import com.indigo.service.query.CrewLookupService;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.workflow.validations.event.CrewAssignmentValidator;
import org.springframework.stereotype.Component;

@Component
public record CrewAssignmentChainComponents(
        CrewAssignmentValidator validator,
        FlightAssignmentRepository assignmentRepository,
        CrewAssignmentProcessor assignmentProcessor,
        CrewLookupCriteriaProcessor criteriaProcessor,
        CrewLookupService lookupProcessor,
        CrewAssignmentDiffService crewDiffService,
        AssignmentPersistenceProcessor persistenceProcessor,
        CrewAssignmentCacheClient cacheClient,
        FlightAssignmentPublisher publisher,
        AssignmentEventMapper eventMapper
) {
}
