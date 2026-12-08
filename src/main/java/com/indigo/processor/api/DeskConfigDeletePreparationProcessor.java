package com.indigo.processor.api;

import com.indigo.adapters.context.DeskConfigDeleteContext;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.design.cor.ChainDecision;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;

@Component
public final class DeskConfigDeletePreparationProcessor {
    public ChainDecision prepare(DeskConfigDeleteContext context) {
        DeskAssignmentConfig config = Objects.requireNonNull(context.getExistingConfig(), "Existing configuration is required");
        config.setDeleted(true);
        config.setActive(false);
        config.setUpdatedBy(context.getActorId());
        config.setUpdatedAt(Instant.now());
        return ChainDecision.CONTINUE;
    }
}
