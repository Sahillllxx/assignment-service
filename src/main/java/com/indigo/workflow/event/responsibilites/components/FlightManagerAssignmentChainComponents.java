package com.indigo.workflow.event.responsibilites.components;

import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.processor.FlightManagerAssignmentProcessor;
import com.indigo.processor.FlightManagerLookupCriteriaProcessor;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.FlightManagerAssignmentDiffService;
import com.indigo.service.cache.FlightManagerAssignmentCacheClient;
import com.indigo.service.persistence.AssignmentPersistenceProcessor;
import com.indigo.service.query.FlightManagerLookupService;
import com.indigo.workflow.validations.event.FlightManagerAssignmentValidator;
import org.springframework.stereotype.Component;

@Component
public record FlightManagerAssignmentChainComponents(
        FlightManagerAssignmentValidator validator,
        FlightAssignmentRepository assignmentRepository,
        FlightManagerAssignmentProcessor assignmentProcessor,
        FlightManagerLookupCriteriaProcessor criteriaProcessor,
        FlightManagerLookupService lookupProcessor,
        FlightManagerAssignmentDiffService diffService,
        AssignmentPersistenceProcessor persistenceProcessor,
        FlightManagerAssignmentCacheClient cacheClient,
        FlightAssignmentPublisher publisher,
        AssignmentEventMapper eventMapper
) {
}
