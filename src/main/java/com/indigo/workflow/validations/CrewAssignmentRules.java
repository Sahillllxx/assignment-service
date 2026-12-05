package com.indigo.workflow.validations;

import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import com.indigo.model.context.CrewAssignmentContext;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@FunctionalInterface
public interface CrewAssignmentRules extends ValidationRule<CrewAssignmentContext> {

    static CrewAssignmentRules contextNotNull() {
        return context -> result(Objects.nonNull(context), "Crew assignment context must not be null");
    }

    static CrewAssignmentRules flightIdRequired() {
        return context -> result(Objects.nonNull(context) && StringUtils.hasText(context.getId()),
                "Crew assignment flight ID must not be blank");
    }

    private static ValidationResult result(boolean valid, String message) {
        return new ValidationResult(valid ? List.of() : List.of(message));
    }
}
