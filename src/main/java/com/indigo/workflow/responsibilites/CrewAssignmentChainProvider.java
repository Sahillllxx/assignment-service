package com.indigo.workflow.responsibilites;

import com.indigo.design.cor.Responsibility;
import com.indigo.design.cor.ResponsibilityChain;
import com.indigo.design.cor.responsibilities.persistence.query.PersistenceQueryResponsibility;
import com.indigo.design.cor.responsibilities.processing.ProcessingResponsibility;
import com.indigo.design.cor.responsibilities.validation.ValidatorResponsibility;
import com.indigo.model.context.CrewAssignmentContext;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.service.CrewAssignmentProcessor;
import com.indigo.service.CrewAssignmentDiffService;
import com.indigo.service.CrewLookupCriteriaProcessor;
import com.indigo.service.CrewLookupProcessor;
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
                                                                   CrewAssignmentDiffService crewDiffService) {
        return new ResponsibilityChain<>(List.of(
                validation(validator),
                assignmentQuery(repository),
                assignmentProcess(assignmentProcessor),
                criteriaProcess(criteriaProcessor),
                crewLookUpProcessor(lookupProcessor),
                resolvedAssignmentQuery(repository),
                crewDiffService(crewDiffService)
        ));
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
