package com.indigo.service.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.indigo.config.AssignmentRedisProperties;
import com.indigo.constants.CacheConstants;
import com.indigo.design.cor.responsibilities.cache.CacheClient;
import com.indigo.model.FlightAssignment;
import com.indigo.adapters.context.DeskAssignmentDiff;
import com.indigo.adapters.context.RoomActivationContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public final class AssignmentCacheService implements CacheClient<RoomActivationContext, Boolean> {

    private static final TypeReference<List<String>> FLIGHT_IDS = new TypeReference<>() {};

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final AssignmentRedisProperties properties;

    @Override
    public Boolean put(String flightId, RoomActivationContext context) {
        FlightAssignment assignment = Objects.requireNonNull(context.getSavedAssignment(), "Saved assignment is required");
        DeskAssignmentDiff diff = Objects.requireNonNull(context.getDeskAssignmentDiff(), "Desk diff is required");
        return syncAssignment(flightId, assignment, diff);
    }

    public Boolean syncAssignment(String flightId, FlightAssignment assignment, DeskAssignmentDiff diff) {
        Objects.requireNonNull(assignment, "Saved assignment is required");
        Objects.requireNonNull(diff, "Desk diff is required");
        if (!flightId.equals(assignment.getFlightId())) {
            throw new IllegalArgumentException("Cache key must match saved assignment flight ID");
        }
        requireKey(properties.getFlightDeskMap(), CacheConstants.FLIGHT_DESK_MAP);
        requireKey(properties.getDeskFlightMap(), CacheConstants.DESK_FLIGHT_MAP);
        Set<String> desks = validIds(assignment.getAssignedDeskIds(), false);
        Set<String> removedDesks = validIds(diff.getRemovedDeskIds(), false);

        try {
            writeFlightMapping(properties.getFlightDeskMap(), flightId, desks);
            updateReverseMappings(properties.getDeskFlightMap(), flightId, removedDesks, false);
            updateReverseMappings(properties.getDeskFlightMap(), flightId, desks, true);
            return true;
        } catch (DataAccessException exception) {
            log.error("Failed to sync Redis desk assignments for flightId={}", flightId, exception);
            return false;
        }
    }

    public Boolean syncUsers(String flightId, FlightAssignment assignment) {
        Objects.requireNonNull(assignment, "Saved assignment is required");
        if (!Objects.equals(flightId, assignment.getFlightId()) || flightId == null || flightId.isBlank()) {
            throw new IllegalArgumentException("Cache key must match saved assignment flight ID");
        }
        requireKey(properties.getFlightUserMap(), CacheConstants.FLIGHT_USER_MAP);
        requireKey(properties.getUserFlightMap(), CacheConstants.USER_FLIGHT_MAP);
        Set<String> users = validIds(assignment.getAssignedUserIds(), true);
        try {
            writeFlightMapping(properties.getFlightUserMap(), flightId, users);
            updateReverseMappings(properties.getUserFlightMap(), flightId, users, true);
            return true;
        } catch (DataAccessException exception) {
            log.error("Failed to sync Redis user assignments for flightId={}", flightId, exception);
            return false;
        }
    }

    public Boolean syncDeskSubscriptionChange(String flightId, FlightAssignment assignment, List<String> removedDeskIds) {
        Objects.requireNonNull(assignment, "Saved assignment is required");
        if (!Objects.equals(flightId, assignment.getFlightId()) || flightId == null || flightId.isBlank()) {
            throw new IllegalArgumentException("Cache key must match saved assignment flight ID");
        }
        requireKey(properties.getFlightDeskMap(), CacheConstants.FLIGHT_DESK_MAP);
        requireKey(properties.getDeskFlightMap(), CacheConstants.DESK_FLIGHT_MAP);
        Set<String> desks = archiveIds(assignment.getAssignedDeskIds(), false);
        Set<String> removedDesks = archiveIds(removedDeskIds, false);
        try {
            writeFlightMapping(properties.getFlightDeskMap(), flightId, desks);
            updateReverseMappings(properties.getDeskFlightMap(), flightId, removedDesks, false);
            updateReverseMappings(properties.getDeskFlightMap(), flightId, desks, true);
            return true;
        } catch (DataAccessException exception) {
            log.error("Failed to sync Redis desk subscription for flightId={}", flightId, exception);
            return false;
        }
    }

    public Boolean syncUserSubscriptionChange(String flightId, FlightAssignment assignment, List<String> removedUserIds) {
        Objects.requireNonNull(assignment, "Saved assignment is required");
        if (!Objects.equals(flightId, assignment.getFlightId()) || flightId == null || flightId.isBlank()) {
            throw new IllegalArgumentException("Cache key must match saved assignment flight ID");
        }
        requireKey(properties.getFlightUserMap(), CacheConstants.FLIGHT_USER_MAP);
        requireKey(properties.getUserFlightMap(), CacheConstants.USER_FLIGHT_MAP);
        Set<String> users = archiveIds(assignment.getAssignedUserIds(), true);
        Set<String> removedUsers = archiveIds(removedUserIds, true);
        try {
            writeFlightMapping(properties.getFlightUserMap(), flightId, users);
            updateReverseMappings(properties.getUserFlightMap(), flightId, removedUsers, false);
            updateReverseMappings(properties.getUserFlightMap(), flightId, users, true);
            return true;
        } catch (DataAccessException exception) {
            log.error("Failed to sync Redis user assignments for flightId={}", flightId, exception);
            return false;
        }
    }

    public boolean archiveFlight(String flightId, List<String> previousDeskIds, List<String> previousUserIds) {
        validateKeys();
        Set<String> desks = archiveIds(previousDeskIds, false);
        Set<String> users = archiveIds(previousUserIds, true);
        try {
            redis.opsForHash().delete(properties.getFlightDeskMap(), flightId);
            redis.opsForHash().delete(properties.getFlightUserMap(), flightId);
            updateReverseMappings(properties.getDeskFlightMap(), flightId, desks, false);
            updateReverseMappings(properties.getUserFlightMap(), flightId, users, false);
            log.info("Archived Redis assignment mappings for flightId={}", flightId);
            return true;
        } catch (DataAccessException | IllegalStateException exception) {
            log.error("Failed to archive Redis assignment mappings for flightId={}", flightId, exception);
            return false;
        }
    }

    String serializeIds(Set<String> ids) {
        try {
            return objectMapper.writeValueAsString(ids);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize Redis assignment IDs", exception);
        }
    }

    private void writeFlightMapping(String key, String flightId, Set<String> ids) {
        if (ids.isEmpty()) {
            redis.opsForHash().delete(key, flightId);
            return;
        }
        redis.opsForHash().put(key, flightId, serializeIds(ids));
    }

    private void updateReverseMappings(String key, String flightId, Set<String> ids, boolean add) {
        for (String id : ids) {
            Object value = redis.opsForHash().get(key, id);
            if (value == null && !add) {
                continue;
            }
            Set<String> flights = readFlightIds(value);
            boolean changed = add ? flights.add(flightId) : flights.remove(flightId);
            if (changed) {
                writeFlightMapping(key, id, flights);
            }
        }
    }

    private Set<String> readFlightIds(Object value) {
        if (value == null) {
            return new LinkedHashSet<>();
        }
        try {
            List<String> flights = objectMapper.readValue(value.toString(), FLIGHT_IDS);
            if (flights == null || flights.stream().anyMatch(flight -> flight == null || flight.isBlank())) {
                throw new IllegalStateException("Redis flight membership must contain valid flight IDs");
            }
            return new LinkedHashSet<>(flights);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to parse Redis flight membership", exception);
        }
    }

    private Set<String> validIds(List<String> ids, boolean normalize) {
        Objects.requireNonNull(ids, "Assignment IDs are required");
        Set<String> result = new LinkedHashSet<>();
        for (String id : ids) {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("Assignment IDs must not contain null or blank values");
            }
            result.add(normalize ? id.trim().toLowerCase(Locale.ROOT) : id);
        }
        return result;
    }

    Set<String> archiveIds(List<String> ids, boolean normalize) {
        Set<String> result = new LinkedHashSet<>();
        if (ids == null) {
            return result;
        }
        for (String id : ids) {
            if (id != null && !id.isBlank()) {
                result.add(normalize ? id.trim().toLowerCase(Locale.ROOT) : id);
            }
        }
        return result;
    }

    void validateKeys() {
        requireKey(properties.getFlightDeskMap(), CacheConstants.FLIGHT_DESK_MAP);
        requireKey(properties.getDeskFlightMap(), CacheConstants.DESK_FLIGHT_MAP);
        requireKey(properties.getFlightUserMap(), CacheConstants.FLIGHT_USER_MAP);
        requireKey(properties.getUserFlightMap(), CacheConstants.USER_FLIGHT_MAP);
    }

    private void requireKey(String key, String name) {
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Redis " + name + " must not be blank");
        }
    }
}
