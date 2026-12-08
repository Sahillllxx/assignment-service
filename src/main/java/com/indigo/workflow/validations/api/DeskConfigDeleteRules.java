package com.indigo.workflow.validations.api;

import com.indigo.adapters.context.DeskConfigDeleteContext;
import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import org.springframework.util.StringUtils;

import java.util.List;

@FunctionalInterface
public interface DeskConfigDeleteRules extends ValidationRule<DeskConfigDeleteContext> {
    static DeskConfigDeleteRules deskIdRequired() {
        return context -> new ValidationResult(context != null && StringUtils.hasText(context.getDeskId())
                ? List.of() : List.of("Desk ID is required"));
    }
}
