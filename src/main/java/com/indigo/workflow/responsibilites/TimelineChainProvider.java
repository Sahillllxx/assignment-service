package com.indigo.workflow.responsibilites;

import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.conditional.ConditionalResponsibility;
import com.indigo.design.cor.responsibilities.cache.CacheResponsibility;
import com.indigo.design.cor.responsibilities.events.producer.EventProducerResponsibility;
import com.indigo.design.cor.responsibilities.persistence.command.PersistenceResponsibility;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.search.SearchClient;
import com.indigo.design.cor.responsibilities.search.SearchEngineResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.mapper.DeskAssignmentMapper;
import com.indigo.model.context.TimelineContext;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.DeskAssignmentDiffService;
import com.indigo.service.FlightAssignmentPublisher;
import com.indigo.service.FlightRoomLookupService;
import com.indigo.service.TimelineAssignmentCacheClient;
import com.indigo.service.TimelineAssignmentProcessor;
import com.indigo.service.TimelineRoomProcessor;
import com.indigo.workflow.validations.TimelineValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Optional;

@Configuration(proxyBeanMethods = false)
class TimelineChainProvider {

    @Bean
    ResponsibilityChain<TimelineContext> timelineChain(TimelineValidator validator,
                                                        FlightRoomLookupService lookupService,
                                                        TimelineRoomProcessor roomProcessor,
                                                        FlightAssignmentRepository assignmentRepository,
                                                        TimelineAssignmentProcessor assignmentProcessor,
                                                        SearchClient<FlightRoomDetails, List<String>> searchClient,
                                                        DeskAssignmentMapper deskAssignmentMapper,
                                                        DeskAssignmentDiffService deskAssignmentDiffService,
                                                        TimelineAssignmentCacheClient cacheClient,
                                                        AssignmentEventMapper eventMapper,
                                                        FlightAssignmentPublisher publisher) {
        return new ResponsibilityChain<>(List.of(
                handleValidation(validator),
                handleRoomQuery(lookupService),
                handleRoomProcessing(roomProcessor),
                handleAssignmentQuery(assignmentRepository),
                handleAssignmentProcessing(assignmentProcessor),
                handleSearch(searchClient, deskAssignmentMapper),
                handleDiffProcessing(deskAssignmentDiffService),
                handlePersistence(assignmentRepository),
                handleCache(cacheClient),
                handlePublish(publisher, eventMapper)
        ));
    }

    private Responsibility<TimelineContext> handleValidation(TimelineValidator validator) {
        return new ValidatorResponsibility<>(validator);
    }

    private Responsibility<TimelineContext> handleRoomQuery(FlightRoomLookupService lookupService) {
        return new PersistenceQueryResponsibility<>(
                lookupService::findByFlightId,
                TimelineContext::getFlightId,
                (context, roomDocument) -> context.setRoomDocument(roomDocument.orElse(null)));
    }

    private Responsibility<TimelineContext> handleRoomProcessing(TimelineRoomProcessor roomProcessor) {
        return new ProcessingResponsibility<>(roomProcessor::process);
    }

    private Responsibility<TimelineContext> handleAssignmentQuery(FlightAssignmentRepository repository) {
        return new PersistenceQueryResponsibility<>(
                repository::findByFlightId,
                TimelineContext::getResolvedFlightId,
                (context, assignment) -> context.setExistingAssignment(assignment.orElse(null)));
    }

    private Responsibility<TimelineContext> handleAssignmentProcessing(TimelineAssignmentProcessor assignmentProcessor) {
        return new ProcessingResponsibility<>(assignmentProcessor::process);
    }

    private Responsibility<TimelineContext> handleSearch(
            SearchClient<FlightRoomDetails, List<String>> searchClient, DeskAssignmentMapper mapper) {
        return new SearchEngineResponsibility<>(searchClient, TimelineContext::getRoomDetail, mapper::mapTimeLineAssignments);
    }

    private Responsibility<TimelineContext> handleDiffProcessing(DeskAssignmentDiffService diffService) {
        return new ProcessingResponsibility<>(diffService::process);
    }

    private Responsibility<TimelineContext> handlePersistence(FlightAssignmentRepository repository) {
        return new PersistenceResponsibility<>(
                repository::save,
                context -> Optional.of(context.getDeskAssignmentDiff().getAssignment()),
                TimelineContext::setSavedAssignment);
    }

    private Responsibility<TimelineContext> handleCache(TimelineAssignmentCacheClient cacheClient) {
        Responsibility<TimelineContext> cache = new CacheResponsibility<>(
                cacheClient,
                context -> context.getSavedAssignment().getFlightId(),
                context -> context,
                TimelineContext::setCacheSynced);
        return new ConditionalResponsibility<>(this::hasDeskChanges, cache);
    }

    private Responsibility<TimelineContext> handlePublish(
            FlightAssignmentPublisher publisher, AssignmentEventMapper mapper) {
        Responsibility<TimelineContext> producer = new EventProducerResponsibility<>(
                publisher, mapper::map, TimelineContext::setEventPublishSubmitted);
        return new ConditionalResponsibility<>(this::hasDeskChanges, producer);
    }

    private boolean hasDeskChanges(TimelineContext context) {
        return context.getDeskAssignmentDiff().isHasChanges();
    }
}
