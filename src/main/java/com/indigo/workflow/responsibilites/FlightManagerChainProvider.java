package com.indigo.workflow.responsibilites;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.cache.CacheResponsibility;
import com.indigo.design.cor.responsibilities.conditional.ConditionalResponsibility;
import com.indigo.design.cor.responsibilities.events.producer.EventProducerResponsibility;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.model.FlightAssignment;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.cache.FlightManagerAssignmentCacheClient;
import com.indigo.service.persistence.AssignmentPersistenceProcessor;
import com.indigo.workflow.responsibilites.components.FlightManagerAssignmentChainComponents;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class FlightManagerChainProvider {

    @Bean
    ResponsibilityChain<FlightManagerAssignmentContext> flightManagerAssignmentChain(FlightManagerAssignmentChainComponents components) {
        return new ResponsibilityChain<>(List.of(
                validation(components),
                assignmentQuery(components.assignmentRepository()),
                assignmentProcesoor(components),
                lookUpCriteria(components),
                lookUpProcessor(components),
                resolvedAssignmentQuery(components.assignmentRepository()),
                flightManagerDifference(components),
                persistence(components.persistenceProcessor()),
                cacheUpdate(components.cacheClient()),
                publishEvent(components.publisher(), components.eventMapper())
        ));
    }

    private ProcessingResponsibility<FlightManagerAssignmentContext> flightManagerDifference(FlightManagerAssignmentChainComponents components) {
        return new ProcessingResponsibility<>(components.diffService()::process);
    }

    private ProcessingResponsibility<FlightManagerAssignmentContext> lookUpProcessor(FlightManagerAssignmentChainComponents components) {
        return new ProcessingResponsibility<>(components.lookupProcessor()::process);
    }

    private ProcessingResponsibility<FlightManagerAssignmentContext> lookUpCriteria(FlightManagerAssignmentChainComponents components) {
        return new ProcessingResponsibility<>(components.criteriaProcessor()::process);
    }

    private ProcessingResponsibility<FlightManagerAssignmentContext> assignmentProcesoor(FlightManagerAssignmentChainComponents components) {
        return new ProcessingResponsibility<>(components.assignmentProcessor()::process);
    }

    private ValidatorResponsibility<FlightManagerAssignmentContext> validation(FlightManagerAssignmentChainComponents components) {
        return new ValidatorResponsibility<>(components.validator());
    }

    private Responsibility<FlightManagerAssignmentContext> persistence(AssignmentPersistenceProcessor persistenceProcessor) {
        return new ConditionalResponsibility<>(this::hasChanges,
                new ProcessingResponsibility<FlightManagerAssignmentContext>(persistenceProcessor::save));
    }

    private Responsibility<FlightManagerAssignmentContext> cacheUpdate(FlightManagerAssignmentCacheClient cacheClient) {
        return new ConditionalResponsibility<>(this::hasActiveAssignment, new CacheResponsibility<>(
                cacheClient,
                context -> context.getLookupCriteria().getFlightId(),
                context -> context,
                FlightManagerAssignmentContext::setCacheSynced));
    }

    private Responsibility<FlightManagerAssignmentContext> publishEvent(FlightAssignmentPublisher publisher,
                                                                        AssignmentEventMapper eventMapper) {
        return new ConditionalResponsibility<>(this::hasChanges, new EventProducerResponsibility<>(
                publisher, eventMapper::map, FlightManagerAssignmentContext::setEventPublishSubmitted));
    }

    private boolean hasChanges(FlightManagerAssignmentContext context) {
        return context.getFlightManagerAssignmentDiff().hasChanges();
    }

    private boolean hasActiveAssignment(FlightManagerAssignmentContext context) {
        FlightAssignment assignment = context.getSavedAssignment() != null
                ? context.getSavedAssignment() : context.getExistingAssignment();
        return assignment != null && assignment.isActive();
    }

    private Responsibility<FlightManagerAssignmentContext> assignmentQuery(FlightAssignmentRepository repository) {
        return new PersistenceQueryResponsibility<>(
                repository::findByFlightId,
                FlightManagerAssignmentContext::getId,
                (context, assignment) -> context.setExistingAssignment(assignment.orElse(null)));
    }

    private Responsibility<FlightManagerAssignmentContext> resolvedAssignmentQuery(FlightAssignmentRepository repository) {
        return new PersistenceQueryResponsibility<>(
                repository::findByFlightId,
                context -> context.getLookupCriteria().getFlightId(),
                (context, assignment) -> context.setExistingAssignment(assignment.orElse(null)));
    }
}
