package com.indigo.design.command;

@FunctionalInterface
public interface Command<C> {

    void execute(C command);

    default String name() {
        return getClass().getSimpleName();
    }
}
