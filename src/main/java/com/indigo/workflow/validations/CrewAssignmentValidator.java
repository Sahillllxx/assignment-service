package com.indigo.workflow.validations;

import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import com.indigo.design.validation.Validator;
import com.indigo.model.context.CrewAssignmentContext;
import org.springframework.stereotype.Component;

@Component
public final class CrewAssignmentValidator implements Validator<CrewAssignmentContext> {
    private final ValidationRule<CrewAssignmentContext> rules = CrewAssignmentRules.contextNotNull()
            .and(CrewAssignmentRules.flightIdRequired());

    @Override
    public ValidationResult isValid(CrewAssignmentContext input) {
        return rules.apply(input);
    }
}
