package com.indigo.design.cor.responsibilities.validation;

import com.indigo.design.context.Context;
import com.indigo.design.cor.ChainDecision;
import com.indigo.design.cor.Responsibility;
import com.indigo.design.validation.Validator;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.function.BiConsumer;

@Slf4j
public final class ValidatorResponsibility<S> implements Responsibility<S> {

    private final Validator<S> validator;
    private final BiConsumer<S, ValidationResult> failureHandler;

    public ValidatorResponsibility(Validator<S> validator) {
        this(validator, (state, result) -> {});
    }

    public ValidatorResponsibility(Validator<S> validator, BiConsumer<S, ValidationResult> failureHandler) {
        this.validator = Objects.requireNonNull(validator, "validator");
        this.failureHandler = Objects.requireNonNull(failureHandler, "failureHandler");
    }

    @Override
    public ChainDecision handle(Context<S> context) {

        Objects.requireNonNull(context, "Validation context must not be null");
        S state = context.getState();
        ValidationResult result = validator.isValid(state);
        if (result == null) {
            throw new IllegalStateException("Validator must return a validation result");
        }
        if (!result.valid()) {
            log.warn("Workflow validation failed: {}", result.validations());
            failureHandler.accept(state, result);
            return ChainDecision.STOP;
        }
        return ChainDecision.CONTINUE;
    }
}
