package com.indigo.workflow.validations.api;

import com.indigo.adapters.context.DeskConfigDeleteContext;
import com.indigo.design.cor.responsibilities.validation.ValidationResult;
import com.indigo.design.validation.ValidationRule;
import com.indigo.design.validation.Validator;
import org.springframework.stereotype.Component;

@Component
public final class DeskConfigDeleteValidator implements Validator<DeskConfigDeleteContext> {
    private final ValidationRule<DeskConfigDeleteContext> rules = DeskConfigDeleteRules.deskIdRequired();

    @Override
    public ValidationResult isValid(DeskConfigDeleteContext input) {
        return rules.apply(input);
    }
}
