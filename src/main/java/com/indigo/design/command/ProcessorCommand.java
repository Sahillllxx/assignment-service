package com.indigo.design.command;

import com.indigo.design.ProcessingResult;
import com.indigo.design.template.ProcessorTemplate;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * Exposes a processor template as a command.
 */
@Slf4j
public abstract class ProcessorCommand<C, S> implements Command<C> {
    private final ProcessorTemplate<C, S> processor;

    protected ProcessorCommand(ProcessorTemplate<C, S> processor) {
        this.processor = Objects.requireNonNull(processor, "processor");
    }

    @Override
    public final void execute(C command) {
        ProcessingResult<S> result = processor.process(command);
        log.debug("Command {} completed with decision={}", name(), result.decision());
    }
}
