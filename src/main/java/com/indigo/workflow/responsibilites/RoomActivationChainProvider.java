package com.indigo.workflow.responsibilites;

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
import com.indigo.model.context.RoomActivationContext;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.repository.ReactivationCommand;
import com.indigo.service.AssignmentCacheService;
import com.indigo.service.DeskAssignmentDiffService;
import com.indigo.service.FlightAssignmentPublisher;
import com.indigo.service.ReactivationProcessor;
import com.indigo.workflow.validations.RoomActivationValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Optional;

@Configuration(proxyBeanMethods = false)
public class RoomActivationChainProvider {

    @Bean
    ResponsibilityChain<RoomActivationContext> roomActivatedChain(RoomActivationDeps deps) {
        return new ResponsibilityChain<>(List.of(
                validation(deps.validator()),
                query(deps.assignmentRepository()),
                reactivationProcessing(deps.reactivationProcessor()),
                reactivationPersistence(deps.reactivationCommand()),
                search(deps.searchClient(), deps.deskAssignmentMapper()),
                diffProcessing(deps.deskAssignmentDiffService()),
                save(deps.assignmentRepository()),
                cache(deps.assignmentCacheService()),
                publish(deps.assignmentPublisher(), deps.assignmentEventMapper())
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

    private Responsibility<RoomActivationContext> reactivationProcessing(ReactivationProcessor processor) {
        return new ProcessingResponsibility<>(processor::process);
    }

    private Responsibility<RoomActivationContext> reactivationPersistence(ReactivationCommand command) {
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

    private Responsibility<RoomActivationContext> save(FlightAssignmentRepository repository) {
        return new PersistenceResponsibility<>(
                repository::save,
                context -> Optional.of(context.getDeskAssignmentDiff().getAssignment()),
                RoomActivationContext::setSavedAssignment);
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
