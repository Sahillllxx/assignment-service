package com.indigo.processor;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.design.cor.ChainDecision;
import com.indigo.model.FlightRoomDocument;
import com.indigo.model.event.FlightRoomDetails;
import com.indigo.model.flightmanager.FlightManagerLookupCriteria;
import com.indigo.service.query.FlightRoomLookupService;
import com.indigo.util.FlightDateParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public final class FlightManagerLookupCriteriaProcessor {

    private final FlightRoomLookupService flightRoomLookupService;

    public ChainDecision process(FlightManagerAssignmentContext context) {
        FlightRoomDetails details = context.getRoomDetail();
        if (details != null && StringUtils.hasText(details.getId()) && !context.getId().equals(details.getId())) {
            log.warn("Skipping flight manager assignment because event and room IDs differ for flightId={}", context.getId());
            return ChainDecision.STOP;
        }
        if (Objects.nonNull(details)) {
            LocalDate date = FlightDateParser.parseDateOfOrigin(details.getDateOfOrigin());
            if (isComplete(details.getFlightNumber(), details.getStartStation(), details.getEndStation(), date)) {
                context.setLookupCriteria(new FlightManagerLookupCriteria(context.getId(),
                        details.getFlightNumber(),
                        details.getStartStation(),
                        details.getEndStation(), date));
                return ChainDecision.CONTINUE;
            }
        }

        FlightRoomDocument room = flightRoomLookupService.findByFlightId(context.getId()).orElse(null);
        if (Objects.isNull(room)) {
            log.warn("Cannot assign flight manager because no flight room was found for flightId={}", context.getId());
            return ChainDecision.STOP;
        }
        if (StringUtils.hasText(room.getId()) && !context.getId().equals(room.getId())) {
            log.warn("Skipping flight manager assignment because event and room IDs differ for flightId={}", context.getId());
            return ChainDecision.STOP;
        }

        LocalDate date = FlightDateParser.parseDateOfOrigin(room.getDateOfOrigin());
        if (Objects.isNull(date)) {
            date = FlightDateParser.parseDateOfOrigin(room.getScheduledStartTime());
        }
        if (!isComplete(room.getFlightNumber(), room.getStartStation(), room.getEndStation(), date)) {
            log.warn("Cannot assign flight manager because flight room lookup data is incomplete for flightId={}",
                    context.getId());
            return ChainDecision.STOP;
        }

        String flightId = StringUtils.hasText(room.getId()) ? room.getId() : context.getId();
        context.setLookupCriteria(new FlightManagerLookupCriteria(flightId,
                room.getFlightNumber(),
                room.getStartStation(),
                room.getEndStation(), date));
        return ChainDecision.CONTINUE;
    }

    private boolean isComplete(Integer flightNumber, String startStation, String endStation, LocalDate date) {
        return Objects.nonNull(flightNumber) && StringUtils.hasText(startStation)
                && StringUtils.hasText(endStation) && Objects.nonNull(date);
    }
}
