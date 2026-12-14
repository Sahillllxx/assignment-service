package com.indigo.service.cache;

import com.indigo.config.AssignmentRedisProperties;
import com.indigo.model.FlightAssignment;
import com.indigo.service.query.ActiveFlightAssignmentQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssignmentCacheRebuildService {

    private static final int DEFAULT_BATCH_CHUNK_SIZE = 2000;
    private static final Duration STARTUP_LOCK_TTL = Duration.ofMinutes(3);

    private final StringRedisTemplate redis;
    private final AssignmentRedisProperties properties;
    private final AssignmentCacheService cacheService;
    private final ActiveFlightAssignmentQuery activeFlightAssignmentQuery;

    public void rebuildFromActiveAssignments() {
        cacheService.validateKeys();
        String lockKey = properties.getFlightDeskMap() + ":init:lock";
        if (!tryAcquireLock(lockKey)) {
            return;
        }

        try {
            List<FlightAssignment> activeAssignments = activeFlightAssignmentQuery.activeAssignments();
            if (activeAssignments.isEmpty()) {
                log.warn("No active flight assignments found in MongoDB; keeping existing Redis state.");
                return;
            }
            long startTimeMillis = System.currentTimeMillis();
            rebuildAllMaps(activeAssignments);
            log.info("Rebuilt Redis assignment maps in {} ms from {} active assignments",
                    System.currentTimeMillis() - startTimeMillis, activeAssignments.size());
        } catch (RuntimeException exception) {
            log.error("Failed to rebuild Redis assignment maps from MongoDB: {}", exception.getMessage(), exception);
        } finally {
            releaseLock(lockKey);
        }
    }

    private boolean tryAcquireLock(String lockKey) {
        try {
            Boolean lockAcquired = redis.opsForValue().setIfAbsent(lockKey, "locked", STARTUP_LOCK_TTL);
            if (!Boolean.TRUE.equals(lockAcquired)) {
                log.info("Another instance is already rebuilding Redis assignment index, skipping initialization.");
                return false;
            }
            return true;
        } catch (DataAccessException exception) {
            log.error("Failed to acquire Redis startup rebuild lock", exception);
            return false;
        }
    }

    private void releaseLock(String lockKey) {
        try {
            redis.delete(lockKey);
        } catch (DataAccessException exception) {
            log.warn("Failed to release Redis startup rebuild lock: {}", exception.getMessage());
        }
    }

    private void rebuildAllMaps(List<FlightAssignment> activeAssignments) {
        Map<String, String> flightDeskEntries = new HashMap<>();
        Map<String, Set<String>> deskFlightSets = new HashMap<>();
        Map<String, String> flightUserEntries = new HashMap<>();
        Map<String, Set<String>> userFlightSets = new HashMap<>();

        for (FlightAssignment assignment : activeAssignments) {
            if (assignment == null || assignment.getFlightId() == null || assignment.getFlightId().isBlank()) {
                continue;
            }
            String flightId = assignment.getFlightId();
            collectMappings(flightId, cacheService.archiveIds(assignment.getAssignedDeskIds(), false),
                    flightDeskEntries, deskFlightSets);
            collectMappings(flightId, cacheService.archiveIds(assignment.getAssignedUserIds(), true),
                    flightUserEntries, userFlightSets);
        }

        rebuildHash(properties.getFlightDeskMap(), flightDeskEntries);
        rebuildHash(properties.getDeskFlightMap(), serializeReverseSets(deskFlightSets));
        rebuildHash(properties.getFlightUserMap(), flightUserEntries);
        rebuildHash(properties.getUserFlightMap(), serializeReverseSets(userFlightSets));
    }

    private void collectMappings(String flightId, Set<String> memberIds,
                                 Map<String, String> flightEntries, Map<String, Set<String>> reverseSets) {
        if (memberIds.isEmpty()) {
            return;
        }
        flightEntries.put(flightId, cacheService.serializeIds(memberIds));
        for (String id : memberIds) {
            reverseSets.computeIfAbsent(id, key -> new LinkedHashSet<>()).add(flightId);
        }
    }

    private Map<String, String> serializeReverseSets(Map<String, Set<String>> reverseSets) {
        Map<String, String> serialized = new HashMap<>(reverseSets.size());
        for (Map.Entry<String, Set<String>> entry : reverseSets.entrySet()) {
            serialized.put(entry.getKey(), cacheService.serializeIds(entry.getValue()));
        }
        return serialized;
    }

    private void rebuildHash(String targetKey, Map<String, String> entries) {
        redis.delete(targetKey);
        if (entries.isEmpty()) {
            return;
        }
        int chunkSize = properties.getBatchChunkSize() > 0 ? properties.getBatchChunkSize() : DEFAULT_BATCH_CHUNK_SIZE;
        if (entries.size() <= chunkSize) {
            redis.opsForHash().putAll(targetKey, entries);
            return;
        }
        Map<String, String> chunk = new HashMap<>(chunkSize);
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            chunk.put(entry.getKey(), entry.getValue());
            if (chunk.size() >= chunkSize) {
                redis.opsForHash().putAll(targetKey, chunk);
                chunk.clear();
            }
        }
        if (!chunk.isEmpty()) {
            redis.opsForHash().putAll(targetKey, chunk);
        }
    }
}
