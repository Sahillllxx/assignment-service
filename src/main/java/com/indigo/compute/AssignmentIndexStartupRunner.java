package com.indigo.compute;

import com.indigo.service.cache.AssignmentCacheRebuildService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

/**
 * Rebuilds the Redis indexes and active assignment maps from Mongo once, after all singletons are
 * initialised but before the web server starts accepting requests.
 */
@Component
@RequiredArgsConstructor
public class AssignmentIndexStartupRunner implements SmartInitializingSingleton {
    private final AssignmentIndexPipeline pipeline;
    private final AssignmentCacheRebuildService assignmentCacheRebuildService;

    @Override
    public void afterSingletonsInstantiated() {
        pipeline.orchestrate();
        assignmentCacheRebuildService.rebuildFromActiveAssignments();
    }
}
