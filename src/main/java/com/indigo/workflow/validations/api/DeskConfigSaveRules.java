package com.indigo.workflow.validations.api;

import com.indigo.adapters.context.DeskConfigSaveContext;
import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import org.springframework.util.StringUtils;

import java.util.List;

@FunctionalInterface
public interface DeskConfigSaveRules extends ValidationRule<DeskConfigSaveContext> {

    static DeskConfigSaveRules deskIdRequired() {
        return context -> result(context != null && context.getRequest() != null
                && StringUtils.hasText(context.getRequest().getDeskId()), "Desk ID is required");
    }

    static DeskConfigSaveRules criteriaTypeRequired() {
        return context -> result(context != null && context.getRequest() != null
                && StringUtils.hasText(context.getRequest().getCriteriaType()), "Criteria Type is required");
    }

    private static ValidationResult result(boolean valid, String message) {
        return new ValidationResult(valid ? List.of() : List.of(message));
    }
}
