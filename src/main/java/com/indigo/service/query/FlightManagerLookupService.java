package com.indigo.service.query;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.client.FlightManagerClient;
import com.indigo.design.cor.ChainDecision;
import com.indigo.model.flightmanager.AllocatedFlightManagerResponse;
import com.indigo.model.flightmanager.FlightManagerLookupCriteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public final class FlightManagerLookupService {
    private final FlightManagerClient flightManagerClient;

    public ChainDecision process(FlightManagerAssignmentContext context) {
        FlightManagerLookupCriteria criteria = context.getLookupCriteria();
        AllocatedFlightManagerResponse response = flightManagerClient.fetchAllocatedFlightManager(
                criteria.getDateOfOrigin(),
                criteria.getStartStation(),
                criteria.getEndStation(),
                criteria.getFlightNumber());

        if (response == null || !StringUtils.hasText(response.getEmailId())) {
            log.info("No flight manager allocated for flightId={} (flightNumber={} {}-{})",
                    criteria.getFlightId(), criteria.getFlightNumber(),
                    criteria.getStartStation(), criteria.getEndStation());
            return ChainDecision.STOP;
        }
        context.setFlightManagerEmail(response.getEmailId().trim());
        return ChainDecision.CONTINUE;
    }
}
