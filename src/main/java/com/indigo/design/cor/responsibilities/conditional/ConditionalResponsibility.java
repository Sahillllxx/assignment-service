package com.indigo.design.cor.responsibilities.conditional;

import com.indigo.design.context.Context;
import com.indigo.design.cor.ChainDecision;
import com.indigo.design.cor.Responsibility;

import java.util.Objects;
import java.util.function.Predicate;

public final class ConditionalResponsibility<S> implements Responsibility<S> {

    private final Predicate<S> condition;
    private final Responsibility<S> delegate;

    public ConditionalResponsibility(Predicate<S> condition, Responsibility<S> delegate) {
        this.condition = Objects.requireNonNull(condition, "condition");
        this.delegate = Objects.requireNonNull(delegate, "delegate");
    }

    @Override
    public ChainDecision handle(Context<S> context) {
        S state = Objects.requireNonNull(context.getState(), "Context must contain a state");
        return condition.test(state) ? delegate.handle(context) : ChainDecision.CONTINUE;
    }
}
