package com.indigo.processor;

import com.indigo.design.cor.ChainDecision;
import com.indigo.model.FlightAssignment;
import com.indigo.adapters.context.CrewAssignmentContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
public final class CrewAssignmentProcessor {

    public ChainDecision process(CrewAssignmentContext context) {
        FlightAssignment assignment = context.getExistingAssignment();
        if (Objects.nonNull(assignment) && !assignment.isActive()) {
            log.info("Skipping crew assignment for flightId={} because assignment is inactive", context.getId());
            return ChainDecision.STOP;
        }
        return ChainDecision.CONTINUE;
    }
}
