package com.indigo.workflow.validations.event;

import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import com.indigo.design.validation.Validator;
import com.indigo.adapters.context.TimelineContext;
import org.springframework.stereotype.Component;

@Component
public final class TimelineValidator implements Validator<TimelineContext> {
    private final ValidationRule<TimelineContext> rules = TimelineRules.contextNotNull()
            .and(TimelineRules.flightIdRequired());

    @Override
    public ValidationResult isValid(TimelineContext input) {
        return rules.apply(input);
    }
}
