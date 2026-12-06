package com.indigo.processor;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.design.cor.ChainDecision;
import com.indigo.model.FlightAssignment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
public final class FlightManagerAssignmentProcessor {

    public ChainDecision process(FlightManagerAssignmentContext context) {
        FlightAssignment assignment = context.getExistingAssignment();
        if (Objects.nonNull(assignment) && !assignment.isActive()) {
            log.info("Skipping flight manager assignment for flightId={} because assignment is inactive", context.getId());
            return ChainDecision.STOP;
        }
        return ChainDecision.CONTINUE;
    }
}
