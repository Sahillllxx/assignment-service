package com.indigo.workflow.event.responsibilites;

import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.conditional.ConditionalResponsibility;
import com.indigo.design.cor.responsibilities.cache.CacheResponsibility;
import com.indigo.design.cor.responsibilities.events.producer.EventProducerResponsibility;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.search.SearchClient;
import com.indigo.design.cor.responsibilities.search.SearchEngineResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.mapper.DeskAssignmentMapper;
import com.indigo.adapters.context.TimelineContext;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.DeskAssignmentDiffService;
import com.indigo.service.persistence.AssignmentPersistenceProcessor;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.service.query.FlightRoomLookupService;
import com.indigo.service.cache.TimelineAssignmentCacheClient;
import com.indigo.processor.TimelineAssignmentProcessor;
import com.indigo.processor.TimelineRoomProcessor;
import com.indigo.workflow.event.responsibilites.components.TimelineChainComponents;
import com.indigo.workflow.validations.event.TimelineValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class TimelineChainProvider {

    @Bean
    ResponsibilityChain<TimelineContext> timelineChain(TimelineChainComponents components) {
        return new ResponsibilityChain<>(List.of(
                validation(components.validator()),
                query(components.lookupService()),
                roomProcessing(components.roomProcessor()),
                assignmentQuery(components.assignmentRepository()),
                assignmentProcessing(components.assignmentProcessor()),
                search(components.searchClient(), components.deskAssignmentMapper()),
                diffProcessing(components.deskAssignmentDiffService()),
                persistence(components.assignmentPersistenceProcessor()),
                cache(components.cacheClient()),
                publish(components.publisher(), components.eventMapper())
        ));
    }

    private Responsibility<TimelineContext> validation(TimelineValidator validator) {
        return new ValidatorResponsibility<>(validator);
    }

    private Responsibility<TimelineContext> query(FlightRoomLookupService lookupService) {
        return new PersistenceQueryResponsibility<>(
                lookupService::findByFlightId,
                TimelineContext::getFlightId,
                (context, roomDocument) -> context.setRoomDocument(roomDocument.orElse(null)));
    }

    private Responsibility<TimelineContext> roomProcessing(TimelineRoomProcessor roomProcessor) {
        return new ProcessingResponsibility<>(roomProcessor::process);
    }

    private Responsibility<TimelineContext> assignmentQuery(FlightAssignmentRepository repository) {
        return new PersistenceQueryResponsibility<>(
                repository::findByFlightId,
                TimelineContext::getResolvedFlightId,
                (context, assignment) -> context.setExistingAssignment(assignment.orElse(null)));
    }

    private Responsibility<TimelineContext> assignmentProcessing(TimelineAssignmentProcessor assignmentProcessor) {
        return new ProcessingResponsibility<>(assignmentProcessor::process);
    }

    private Responsibility<TimelineContext> search(
            SearchClient<FlightRoomDetails, List<String>> searchClient, DeskAssignmentMapper mapper) {
        return new SearchEngineResponsibility<>(searchClient, TimelineContext::getRoomDetail, mapper::mapTimeLineAssignments);
    }

    private Responsibility<TimelineContext> diffProcessing(DeskAssignmentDiffService diffService) {
        return new ProcessingResponsibility<>(diffService::process);
    }

    private Responsibility<TimelineContext> persistence(AssignmentPersistenceProcessor processor) {
        return new ProcessingResponsibility<>(processor::save);
    }

    private Responsibility<TimelineContext> cache(TimelineAssignmentCacheClient cacheClient) {
        Responsibility<TimelineContext> cache = new CacheResponsibility<>(
                cacheClient,
                context -> context.getSavedAssignment().getFlightId(),
                context -> context,
                TimelineContext::setCacheSynced);
        return new ConditionalResponsibility<>(this::hasDeskChanges, cache);
    }

    private Responsibility<TimelineContext> publish(
            FlightAssignmentPublisher publisher, AssignmentEventMapper mapper) {
        Responsibility<TimelineContext> producer = new EventProducerResponsibility<>(
                publisher, mapper::map, TimelineContext::setEventPublishSubmitted);
        return new ConditionalResponsibility<>(this::hasDeskChanges, producer);
    }

    private boolean hasDeskChanges(TimelineContext context) {
        return context.getDeskAssignmentDiff().isHasChanges();
    }
}
