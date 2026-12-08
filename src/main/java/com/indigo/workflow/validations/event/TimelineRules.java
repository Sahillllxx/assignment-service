package com.indigo.workflow.validations.event;

import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import com.indigo.adapters.context.TimelineContext;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@FunctionalInterface
public interface TimelineRules extends ValidationRule<TimelineContext> {

    static TimelineRules contextNotNull() {
        return context -> result(Objects.nonNull(context), "Timeline context must not be null");
    }

    static TimelineRules flightIdRequired() {
        return context -> result(Objects.nonNull(context) && StringUtils.hasText(context.getFlightId()),
                "Timeline flight ID must not be blank");
    }

    private static ValidationResult result(boolean valid, String message) {
        return new ValidationResult(valid ? List.of() : List.of(message));
    }
}
