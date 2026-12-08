package com.indigo.workflow.validations.event;

import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import com.indigo.adapters.context.CrewAssignmentContext;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

@FunctionalInterface
public interface CrewAssignmentRules extends ValidationRule<CrewAssignmentContext> {

    static CrewAssignmentRules contextNotNull() {
        return context -> result(Objects.nonNull(context), "Crew assignment context must not be null");
    }

    static CrewAssignmentRules flightIdRequired() {
        return context -> result(Objects.nonNull(context) && StringUtils.hasText(context.getId()),
                "Crew assignment flight ID must not be blank");
    }

    static CrewAssignmentRules featureEnabled(BooleanSupplier enabled) {
        return context -> result(enabled.getAsBoolean(), "Crew assignment is disabled");
    }

    static CrewAssignmentRules decryptorAvailable(BooleanSupplier available) {
        return context -> result(available.getAsBoolean(), "Crew email decryptor is unavailable");
    }

    private static ValidationResult result(boolean valid, String message) {
        return new ValidationResult(valid ? List.of() : List.of(message));
    }
}
