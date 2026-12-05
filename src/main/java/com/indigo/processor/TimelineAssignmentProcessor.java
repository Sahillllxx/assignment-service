package com.indigo.processor;

import com.indigo.design.cor.ChainDecision;
import com.indigo.mapper.TimelineRoomDetailMapper;
import com.indigo.model.FlightAssignment;
import com.indigo.adapters.context.TimelineContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public final class TimelineAssignmentProcessor {

    private final TimelineRoomDetailMapper roomDetailMapper;

    public ChainDecision process(TimelineContext context) {
        Objects.requireNonNull(context, "Timeline context is required");
        FlightAssignment assignment = context.getExistingAssignment();
        if (assignment != null && !assignment.isActive()) {
            log.info("Skipping timeline assignment evaluation for flightId={} because assignment is inactive",
                    context.getResolvedFlightId());
            return ChainDecision.STOP;
        }
        context.setRoomDetail(roomDetailMapper.map(context));
        return ChainDecision.CONTINUE;
    }

}
