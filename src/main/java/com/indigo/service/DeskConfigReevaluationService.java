package com.indigo.service;

import com.indigo.adapters.context.DeskAssignmentDiff;
import com.indigo.compute.index.model.AssignmentIndexSnapshot;
import com.indigo.compute.query.service.DeskQueryService;
import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.mapper.TimelineRoomDetailMapper;
import com.indigo.model.FlightAssignment;
import com.indigo.model.FlightRoomDocument;
import com.indigo.model.event.AssignmentUpdateReason;
import com.indigo.repository.AssignmentUpsertWriter;
import com.indigo.service.cache.AssignmentCacheService;
import com.indigo.service.query.ActiveFlightAssignmentQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public final class DeskConfigReevaluationService {
    private final ActiveFlightAssignmentQuery query;
    private final TimelineRoomDetailMapper roomMapper;
    private final DeskQueryService deskQuery;
    private final TargetedDeskAssignmentDiffService diffService;
    private final AssignmentUpsertWriter writer;
    private final AssignmentCacheService cache;
    private final AssignmentEventMapper eventMapper;
    private final FlightAssignmentPublisher publisher;

    public void reevaluate(String deskId, AssignmentIndexSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "Assignment index snapshot is required");
        reevaluate(deskId, snapshot, AssignmentUpdateReason.DESK_CONFIG_UPDATED);
    }

    public void reevaluateDeleted(String deskId) {
        reevaluate(deskId, null, AssignmentUpdateReason.DESK_CONFIG_DELETED);
    }

    private void reevaluate(String deskId, AssignmentIndexSnapshot snapshot, AssignmentUpdateReason reason) {
        if (!StringUtils.hasText(deskId)) {
            throw new IllegalArgumentException("Desk ID is required for re-evaluation");
        }
        Map<String, FlightRoomDocument> rooms = activeRooms();
        Map<String, FlightAssignment> assignments = new LinkedHashMap<>();
        for (FlightAssignment assignment : query.assignments(List.copyOf(rooms.keySet()))) {
            assignments.put(assignment.getFlightId(), assignment);
        }
        int changed = 0;
        for (Map.Entry<String, FlightRoomDocument> room : rooms.entrySet()) {
            String flightId = room.getKey();
            FlightAssignment existing = assignments.get(flightId);
            if (existing != null && !existing.isActive()) {
                continue;
            }
            boolean matches = reason != AssignmentUpdateReason.DESK_CONFIG_DELETED
                    && deskQuery.searchDesks(roomMapper.map(room.getValue(), flightId), snapshot).contains(deskId);
            DeskAssignmentDiff diff = diffService.calculate(flightId, existing, deskId, matches);
            if (!diff.isHasChanges()) {
                continue;
            }
            saveAndPublish(flightId, diff, reason);
            changed++;
        }
        log.info("Desk re-evaluation completed for deskId={}, activeRooms={}, changedFlights={}",
                deskId, rooms.size(), changed);
    }

    private Map<String, FlightRoomDocument> activeRooms() {
        Map<String, FlightRoomDocument> rooms = new LinkedHashMap<>();
        for (FlightRoomDocument room : query.activeRooms()) {
            String flightId = room.getId() != null ? room.getId() : room.getLegId();
            if (!StringUtils.hasText(flightId)) {
                log.warn("Skipping active flight room without a flight ID");
                continue;
            }
            if (rooms.putIfAbsent(flightId, room) != null) {
                throw new IllegalStateException("Duplicate active flight room for flightId=" + flightId);
            }
        }
        return rooms;
    }

    private void saveAndPublish(String flightId, DeskAssignmentDiff diff, AssignmentUpdateReason reason) {
        FlightAssignment saved = Objects.requireNonNull(
                writer.upsert(flightId, diff.getAssignment(), true, false), "Saved flight assignment is required");
        if (!Boolean.TRUE.equals(cache.syncAssignment(flightId, saved, diff))) {
            throw new IllegalStateException("Failed to sync desk mappings for flightId=" + flightId);
        }
        if (!Boolean.TRUE.equals(publisher.publish(eventMapper.mapDeskConfigChange(saved, diff, reason)))) {
            throw new IllegalStateException("Failed to submit desk assignment event for flightId=" + flightId);
        }
    }
}
