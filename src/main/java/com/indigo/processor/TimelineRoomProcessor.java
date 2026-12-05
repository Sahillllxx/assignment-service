package com.indigo.processor;

import com.indigo.design.cor.ChainDecision;
import com.indigo.model.FlightRoomDocument;
import com.indigo.adapters.context.TimelineContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Slf4j
@Component
public final class TimelineRoomProcessor {

    public static final String ACTIVE = "ACTIVE";

    public ChainDecision process(TimelineContext context) {
        Objects.requireNonNull(context, "Timeline context is required");
        FlightRoomDocument room = context.getRoomDocument();
        if (Objects.isNull(room)) {
            log.warn("Flight room document not found for flightId={}", context.getFlightId());
            return ChainDecision.STOP;
        }
        if (!ACTIVE.equalsIgnoreCase(room.getRoomStatus())) {
            log.info("Skipping timeline event for flightId={} because room status is {}", context.getFlightId(), room.getRoomStatus());
            return ChainDecision.STOP;
        }
        String resolvedFlightId = StringUtils.hasText(room.getId()) ? room.getId()
                : StringUtils.hasText(room.getLegId()) ? room.getLegId() : context.getFlightId();
        context.setResolvedFlightId(resolvedFlightId);
        return ChainDecision.CONTINUE;
    }
}
