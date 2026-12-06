package com.indigo.design.command;

import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

/**
 * Runs commands in registration order. Each command is isolated: a failure is
 * logged and the remaining commands still run, so the invoker never throws.
 */
@Slf4j
public final class CommandInvoker<C> {
    private final List<Command<C>> commands;

    public CommandInvoker(List<? extends Command<C>> commands) {
        Objects.requireNonNull(commands, "commands");
        if (commands.isEmpty()) {
            throw new IllegalArgumentException("Command invoker must contain at least one command");
        }
        this.commands = List.copyOf(commands);
    }

    public void invoke(C input) {
        commands.forEach(command -> {
            try {
                command.execute(input);
            } catch (RuntimeException exception) {
                log.error("Command {} failed, continuing with remaining commands", command.name(), exception);
            }
        });
    }
}
