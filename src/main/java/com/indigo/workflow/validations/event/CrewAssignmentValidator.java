package com.indigo.workflow.validations.event;

import com.indigo.config.CrewApiProperties;
import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import com.indigo.design.validation.Validator;
import com.indigo.adapters.context.CrewAssignmentContext;
import com.indigo.security.CrewEmailDecryptor;
import org.springframework.stereotype.Component;

@Component
public final class CrewAssignmentValidator implements Validator<CrewAssignmentContext> {
    private final ValidationRule<CrewAssignmentContext> rules;

    public CrewAssignmentValidator(CrewApiProperties properties, CrewEmailDecryptor decryptor) {
        rules = CrewAssignmentRules.contextNotNull()
                .and(CrewAssignmentRules.flightIdRequired())
                .and(CrewAssignmentRules.featureEnabled(properties::isEnabled))
                .and(CrewAssignmentRules.decryptorAvailable(decryptor::isAvailable));
    }

    @Override
    public ValidationResult isValid(CrewAssignmentContext input) {
        return rules.apply(input);
    }
}
