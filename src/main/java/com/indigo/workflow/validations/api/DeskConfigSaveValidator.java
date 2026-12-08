package com.indigo.workflow.validations.api;

import com.indigo.adapters.context.DeskConfigSaveContext;
import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import com.indigo.design.validation.Validator;
import org.springframework.stereotype.Component;

@Component
public final class DeskConfigSaveValidator implements Validator<DeskConfigSaveContext> {
    private final ValidationRule<DeskConfigSaveContext> rules = DeskConfigSaveRules.deskIdRequired()
            .and(DeskConfigSaveRules.criteriaTypeRequired());

    @Override
    public ValidationResult isValid(DeskConfigSaveContext input) {
        return rules.apply(input);
    }
}
