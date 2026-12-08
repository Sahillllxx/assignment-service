package com.indigo.workflow.event.responsibilites;

import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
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
import com.indigo.adapters.context.RoomActivationContext;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.repository.ReactivationCommand;
import com.indigo.service.cache.AssignmentCacheService;
import com.indigo.service.persistence.AssignmentPersistenceProcessor;
import com.indigo.service.DeskAssignmentDiffService;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.processor.ReactivationProcessor;
import com.indigo.workflow.event.responsibilites.components.RoomActivationChainComponents;
import com.indigo.workflow.validations.event.RoomActivationValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Optional;

@Configuration(proxyBeanMethods = false)
public class RoomActivationChainProvider {

    @Bean
    ResponsibilityChain<RoomActivationContext> roomActivatedChain(RoomActivationChainComponents components) {
        return new ResponsibilityChain<>(List.of(
                validation(components.validator()),
                query(components.assignmentRepository()),
                reactivationProcessing(components.reactivationProcessor()),
                reactivationCommand(components.reactivationCommand()),
                search(components.searchClient(), components.deskAssignmentMapper()),
                diffProcessing(components.deskAssignmentDiffService()),
                save(components.assignmentPersistenceProcessor()),
                cache(components.assignmentCacheService()),
                publish(components.assignmentPublisher(), components.assignmentEventMapper())
        ));
    }

    public Responsibility<RoomActivationContext> validation(RoomActivationValidator validator) {
        return new ValidatorResponsibility<>(validator);
    }

    private Responsibility<RoomActivationContext> query(FlightAssignmentRepository repository) {
        return new PersistenceQueryResponsibility<>(
                repository::findByFlightId,
                RoomActivationContext::requireFlightId,
                (context, assignment) -> context.setExistingAssignment(assignment.orElse(null)));
    }

    private Responsibility<RoomActivationContext> reactivationProcessing(ReactivationProcessor reactivationProcessor) {
        return new ProcessingResponsibility<>(reactivationProcessor::process);
    }

    private Responsibility<RoomActivationContext> reactivationCommand(ReactivationCommand command) {
        return new PersistenceResponsibility<>(
                command,
                context -> Optional.ofNullable(context.getReactivationAssignmentId()),
                (context, assignment) -> {
                    context.setExistingAssignment(assignment);
                    context.setWasReactivated(true);
                    context.setReactivationAssignmentId(null);
                });
    }

    private Responsibility<RoomActivationContext> search(
            SearchClient<FlightRoomDetails, List<String>> searchClient, DeskAssignmentMapper mapper) {
        return new SearchEngineResponsibility<>(
                searchClient, RoomActivationContext::getRoomDetail, mapper::appendDeskAssignments);
    }

    private Responsibility<RoomActivationContext> diffProcessing(DeskAssignmentDiffService service) {
        return new ProcessingResponsibility<>(service::process);
    }

    private Responsibility<RoomActivationContext> save(AssignmentPersistenceProcessor processor) {
        return new ProcessingResponsibility<>(processor::save);
    }

    private Responsibility<RoomActivationContext> cache(AssignmentCacheService service) {
        return new CacheResponsibility<>(
                service,
                context -> context.getSavedAssignment().getFlightId(),
                context -> context,
                RoomActivationContext::setCacheSynced);
    }

    private Responsibility<RoomActivationContext> publish(
            FlightAssignmentPublisher publisher, AssignmentEventMapper mapper) {
        return new EventProducerResponsibility<>(
                publisher, mapper::map, RoomActivationContext::setEventPublishSubmitted);
    }
}
