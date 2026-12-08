package com.indigo.workflow.validations.event;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.config.FlightManagerApiProperties;
import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import com.indigo.design.validation.Validator;
import org.springframework.stereotype.Component;

@Component
public final class FlightManagerAssignmentValidator implements Validator<FlightManagerAssignmentContext> {
    private final ValidationRule<FlightManagerAssignmentContext> rules;

    public FlightManagerAssignmentValidator(FlightManagerApiProperties properties) {
        rules = FlightManagerAssignmentRules.contextNotNull()
                .and(FlightManagerAssignmentRules.flightIdRequired())
                .and(FlightManagerAssignmentRules.featureEnabled(properties::isEnabled));
    }

    @Override
    public ValidationResult isValid(FlightManagerAssignmentContext input) {
        return rules.apply(input);
    }
}
