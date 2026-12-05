package com.indigo.service.cache;

import com.indigo.design.cor.responsibilities.cache.CacheClient;
import com.indigo.adapters.context.TimelineContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public final class TimelineAssignmentCacheClient implements CacheClient<TimelineContext, Boolean> {

    private final AssignmentCacheService assignmentCacheService;

    @Override
    public Boolean put(String flightId, TimelineContext context) {
        return assignmentCacheService.syncAssignment(
                flightId, context.getSavedAssignment(), context.getDeskAssignmentDiff());
    }
}
