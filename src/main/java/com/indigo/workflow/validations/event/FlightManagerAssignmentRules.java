package com.indigo.workflow.validations.event;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

@FunctionalInterface
public interface FlightManagerAssignmentRules extends ValidationRule<FlightManagerAssignmentContext> {

    static FlightManagerAssignmentRules contextNotNull() {
        return context -> result(Objects.nonNull(context), "Flight manager assignment context must not be null");
    }

    static FlightManagerAssignmentRules flightIdRequired() {
        return context -> result(Objects.nonNull(context) && StringUtils.hasText(context.getId()),
                "Flight manager assignment flight ID must not be blank");
    }

    static FlightManagerAssignmentRules featureEnabled(BooleanSupplier enabled) {
        return context -> result(enabled.getAsBoolean(), "Flight manager assignment is disabled");
    }

    private static ValidationResult result(boolean valid, String message) {
        return new ValidationResult(valid ? List.of() : List.of(message));
    }
}
