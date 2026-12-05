package com.indigo.service.cache;

import com.indigo.design.cor.responsibilities.cache.CacheClient;
import com.indigo.model.FlightAssignment;
import com.indigo.adapters.context.CrewAssignmentContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public final class CrewAssignmentCacheClient implements CacheClient<CrewAssignmentContext, Boolean> {
    private final AssignmentCacheService assignmentCacheService;

    @Override
    public Boolean put(String flightId, CrewAssignmentContext context) {
        FlightAssignment assignment = context.getSavedAssignment() != null
                ? context.getSavedAssignment() : context.getExistingAssignment();
        return assignmentCacheService.syncUsers(flightId, assignment);
    }
}
