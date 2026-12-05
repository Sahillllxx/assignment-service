package com.indigo.workflow.responsibilites;

import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.cache.CacheResponsibility;
import com.indigo.design.cor.responsibilities.conditional.ConditionalResponsibility;
import com.indigo.model.FlightAssignment;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.events.producer.EventProducerResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.model.context.CrewAssignmentContext;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.CrewAssignmentProcessor;
import com.indigo.service.CrewAssignmentCacheClient;
import com.indigo.service.AssignmentPersistenceProcessor;
import com.indigo.service.CrewAssignmentDiffService;
import com.indigo.service.CrewLookupCriteriaProcessor;
import com.indigo.service.CrewLookupProcessor;
import com.indigo.service.FlightAssignmentPublisher;
import com.indigo.workflow.validations.CrewAssignmentValidator;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class CrewAssignmentChainProvider {

    @Bean
    ResponsibilityChain<CrewAssignmentContext> crewAssignmentChain(CrewAssignmentValidator validator,
                                                                   FlightAssignmentRepository repository,
                                                                   CrewAssignmentProcessor assignmentProcessor,
                                                                   CrewLookupCriteriaProcessor criteriaProcessor,
                                                                   CrewLookupProcessor lookupProcessor,
                                                                   CrewAssignmentDiffService crewDiffService,
                                                                   AssignmentPersistenceProcessor persistenceProcessor,
                                                                   CrewAssignmentCacheClient cacheClient,
                                                                   FlightAssignmentPublisher publisher,
                                                                   AssignmentEventMapper eventMapper) {
        return new ResponsibilityChain<>(List.of(
                validation(validator),
                assignmentQuery(repository),
                assignmentProcess(assignmentProcessor),
                criteriaProcess(criteriaProcessor),
                crewLookUpProcessor(lookupProcessor),
                resolvedAssignmentQuery(repository),
                crewDiffService(crewDiffService),
                crewPersistence(persistenceProcessor),
                cacheUpdate(cacheClient),
                publishEvent(publisher, eventMapper)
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

    private ProcessingResponsibility<CrewAssignmentContext> crewLookUpProcessor(CrewLookupProcessor lookupProcessor) {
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
