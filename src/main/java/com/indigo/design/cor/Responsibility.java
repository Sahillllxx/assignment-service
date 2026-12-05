package com.indigo.design.cor;

import com.indigo.design.context.Context;

@FunctionalInterface
public interface Responsibility<S> {
    ChainDecision handle(Context<S> context);
}
