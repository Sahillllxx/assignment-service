package com.indigo.service.cache;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.design.cor.responsibilities.cache.CacheClient;
import com.indigo.model.FlightAssignment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public final class FlightManagerAssignmentCacheClient implements CacheClient<FlightManagerAssignmentContext, Boolean> {
    private final AssignmentCacheService assignmentCacheService;

    @Override
    public Boolean put(String flightId, FlightManagerAssignmentContext context) {
        FlightAssignment assignment = context.getSavedAssignment() != null
                ? context.getSavedAssignment() : context.getExistingAssignment();
        return assignmentCacheService.syncUsers(flightId, assignment);
    }
}
