package com.indigo.workflow.event.responsibilites;

import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.cache.CacheResponsibility;
import com.indigo.design.cor.responsibilities.events.producer.EventProducerResponsibility;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.mapper.ArchiveEventMapper;
import com.indigo.adapters.context.RoomArchiveContext;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.cache.ArchiveAssignmentCacheClient;
import com.indigo.processor.ArchiveProcessor;
import com.indigo.service.persistence.ArchivePersistenceService;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.workflow.event.responsibilites.components.RoomArchiveChainComponents;
import com.indigo.workflow.validations.event.RoomArchiveValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class RoomArchiveChainProvider {

    @Bean
    ResponsibilityChain<RoomArchiveContext> roomArchivedChain(RoomArchiveChainComponents components) {
        return new ResponsibilityChain<>(List.of(
                validation(components.validator()),
                query(components.assignmentRepository()),
                archiveProcessing(components.archiveProcessor()),
                persistence(components.archivePersistenceService()),
                caching(components.archiveCacheClient()),
                publishing(components.publisher(), components.eventMapper())
        ));
    }

    private Responsibility<RoomArchiveContext> validation(RoomArchiveValidator validator) {
        return new ValidatorResponsibility<>(validator);
    }

    private Responsibility<RoomArchiveContext> query(FlightAssignmentRepository repository) {
        return new PersistenceQueryResponsibility<>(
                repository::findByFlightId,
                RoomArchiveContext::getId,
                (context, assignment) -> context.setExistingAssignment(assignment.orElse(null)));
    }

    private Responsibility<RoomArchiveContext> archiveProcessing(ArchiveProcessor archiveProcessor) {
        return new ProcessingResponsibility<>(archiveProcessor::process);
    }

    private Responsibility<RoomArchiveContext> persistence(ArchivePersistenceService processor) {
        return new ProcessingResponsibility<>(processor::save);
    }

    private Responsibility<RoomArchiveContext> caching(ArchiveAssignmentCacheClient cacheClient) {
        return new CacheResponsibility<>(
                cacheClient,
                context -> context.getSavedAssignment().getFlightId(),
                context -> context,
                RoomArchiveContext::setCacheSynced);
    }

    private Responsibility<RoomArchiveContext> publishing(FlightAssignmentPublisher publisher, ArchiveEventMapper archiveEventMapper) {
        return new EventProducerResponsibility<>(
                publisher, archiveEventMapper::map, RoomArchiveContext::setEventPublishSubmitted);
    }
}
