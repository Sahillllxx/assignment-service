package com.indigo.workflow.event.responsibilites;

import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.cache.CacheResponsibility;
import com.indigo.design.cor.responsibilities.conditional.ConditionalResponsibility;
import com.indigo.model.FlightAssignment;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.events.producer.EventProducerResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.adapters.context.CrewAssignmentContext;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.processor.CrewAssignmentProcessor;
import com.indigo.service.cache.CrewAssignmentCacheClient;
import com.indigo.service.persistence.AssignmentPersistenceProcessor;
import com.indigo.service.CrewAssignmentDiffService;
import com.indigo.processor.CrewLookupCriteriaProcessor;
import com.indigo.service.query.CrewLookupService;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.workflow.event.responsibilites.components.CrewAssignmentChainComponents;
import com.indigo.workflow.validations.event.CrewAssignmentValidator;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class CrewAssignmentChainProvider {

    @Bean
    ResponsibilityChain<CrewAssignmentContext> crewAssignmentChain(CrewAssignmentChainComponents components) {
        return new ResponsibilityChain<>(List.of(
                validation(components.validator()),
                assignmentQuery(components.assignmentRepository()),
                assignmentProcess(components.assignmentProcessor()),
                criteriaProcess(components.criteriaProcessor()),
                crewLookUpProcessor(components.lookupProcessor()),
                resolvedAssignmentQuery(components.assignmentRepository()),
                crewDiffService(components.crewDiffService()),
                crewPersistence(components.persistenceProcessor()),
                cacheUpdate(components.cacheClient()),
                publishEvent(components.publisher(), components.eventMapper())
        ));
    }

    private @NonNull ConditionalResponsibility<CrewAssignmentContext> publishEvent(FlightAssignmentPublisher publisher, AssignmentEventMapper eventMapper) {
        return new ConditionalResponsibility<>(this::hasChanges, publish(publisher, eventMapper));
    }

    private ConditionalResponsibility<CrewAssignmentContext> cacheUpdate(CrewAssignmentCacheClient cacheClient) {
        return new ConditionalResponsibility<>(this::hasActiveAssignment, cache(cacheClient));
    }

    private ConditionalResponsibility<CrewAssignmentContext> crewPersistence(AssignmentPersistenceProcessor persistenceProcessor) {
        return new ConditionalResponsibility<>(this::hasChanges, new ProcessingResponsibility<>(persistenceProcessor::save));
    }

    private boolean hasChanges(CrewAssignmentContext context) {
        return context.getCrewAssignmentDiff().hasChanges();
    }

    private boolean hasActiveAssignment(CrewAssignmentContext context) {
        FlightAssignment assignment = context.getSavedAssignment() != null
                ? context.getSavedAssignment() : context.getExistingAssignment();
        return assignment != null && assignment.isActive();
    }

    private Responsibility<CrewAssignmentContext> cache(CrewAssignmentCacheClient cacheClient) {
        return new CacheResponsibility<>(
                cacheClient,
                context -> context.getLookupCriteria().getFlightId(),
                crewAssignmentContext -> crewAssignmentContext,
                CrewAssignmentContext::setCacheSynced);
    }

    private Responsibility<CrewAssignmentContext> publish(FlightAssignmentPublisher publisher, AssignmentEventMapper eventMapper) {
        return new EventProducerResponsibility<>(publisher, eventMapper::map, CrewAssignmentContext::setEventPublishSubmitted);
    }

    private ProcessingResponsibility<CrewAssignmentContext> crewDiffService(CrewAssignmentDiffService crewDiffService) {
        return new ProcessingResponsibility<>(crewDiffService::process);
    }

    private ProcessingResponsibility<CrewAssignmentContext> crewLookUpProcessor(CrewLookupService lookupProcessor) {
        return new ProcessingResponsibility<>(lookupProcessor::process);
    }

    private ProcessingResponsibility<CrewAssignmentContext> criteriaProcess(CrewLookupCriteriaProcessor criteriaProcessor) {
        return new ProcessingResponsibility<>(criteriaProcessor::process);
    }

    private ProcessingResponsibility<CrewAssignmentContext> assignmentProcess(CrewAssignmentProcessor assignmentProcessor) {
        return new ProcessingResponsibility<>(assignmentProcessor::process);
    }

    private ValidatorResponsibility<CrewAssignmentContext> validation(CrewAssignmentValidator validator) {
        return new ValidatorResponsibility<>(validator);
    }

    private Responsibility<CrewAssignmentContext> assignmentQuery(FlightAssignmentRepository repository) {
        return new PersistenceQueryResponsibility<>(
                repository::findByFlightId,
                CrewAssignmentContext::getId,
                (context, assignment) -> context.setExistingAssignment(assignment.orElse(null)));
    }

    private Responsibility<CrewAssignmentContext> resolvedAssignmentQuery(FlightAssignmentRepository repository) {
        return new PersistenceQueryResponsibility<>(
                repository::findByFlightId,
                context -> context.getLookupCriteria().getFlightId(),
                (context, assignment) -> context.setExistingAssignment(assignment.orElse(null)));
    }
}
