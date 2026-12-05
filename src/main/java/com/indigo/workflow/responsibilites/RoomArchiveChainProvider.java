package com.indigo.workflow.responsibilites;

import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.cache.CacheResponsibility;
import com.indigo.design.cor.responsibilities.events.producer.EventProducerResponsibility;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.mapper.ArchiveEventMapper;
import com.indigo.model.context.RoomArchiveContext;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.ArchiveAssignmentCacheClient;
import com.indigo.service.ArchiveProcessor;
import com.indigo.service.ArchivePersistenceProcessor;
import com.indigo.service.FlightAssignmentPublisher;
import com.indigo.workflow.validations.RoomArchiveValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class RoomArchiveChainProvider {

    @Bean
    ResponsibilityChain<RoomArchiveContext> roomArchivedChain(RoomArchiveDeps deps) {
        return new ResponsibilityChain<>(List.of(
                validation(deps.validator()),
                query(deps.assignmentRepository()),
                archiveProcessing(deps.archiveProcessor()),
                persistence(deps.archivePersistenceProcessor()),
                caching(deps.archiveCacheClient()),
                publishing(deps.publisher(), deps.eventMapper())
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

    private Responsibility<RoomArchiveContext> persistence(ArchivePersistenceProcessor processor) {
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
