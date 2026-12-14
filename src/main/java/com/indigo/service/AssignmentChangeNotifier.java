package com.indigo.service;

import com.indigo.event.publisher.FlightAssignmentPublisher;
import com.indigo.mapper.AssignmentEventMapper;
import com.indigo.model.AssignmentTarget;
import com.indigo.model.AssignmentTargetType;
import com.indigo.model.FlightAssignment;
import com.indigo.model.event.AssignmentUpdateReason;
import com.indigo.service.cache.AssignmentCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssignmentChangeNotifier {

    private final AssignmentCacheService assignmentCacheService;
    private final AssignmentEventMapper assignmentEventMapper;
    private final FlightAssignmentPublisher flightAssignmentPublisher;

    public void notifyAdded(FlightAssignment saved, AssignmentTarget target, AssignmentUpdateReason reason) {
        AssignmentTargetType type = target.targetType();
        syncCache(type, saved.getFlightId(), saved, List.of());
        publish(saved, reason, type.addedDesks(target.getAssigneeId()), List.of(), List.of());
    }

    public void notifyRemoved(FlightAssignment saved, AssignmentTarget target, boolean stillAssignedByOtherSource,
                              AssignmentUpdateReason reason) {
        AssignmentTargetType type = target.targetType();
        List<String> removedDesks = stillAssignedByOtherSource ? List.of() : type.removedDesks(target.getAssigneeId());
        List<String> removedUsers = stillAssignedByOtherSource ? List.of() : type.removedUsers(target.getAssigneeId());

        if (!stillAssignedByOtherSource) {
            List<String> removedIds = type == AssignmentTargetType.DESK ? removedDesks : removedUsers;
            syncCache(type, saved.getFlightId(), saved, removedIds);
        }
        publish(saved, reason, List.of(), removedDesks, removedUsers);
    }

    private void syncCache(AssignmentTargetType type, String flightId, FlightAssignment saved, List<String> removedIds) {
        try {
            type.syncCache(assignmentCacheService, flightId, saved, removedIds);
        } catch (RuntimeException exception) {
            log.error("Failed to sync Redis for flightId={}, targetType={}", flightId, type, exception);
        }
    }

    private void publish(FlightAssignment saved, AssignmentUpdateReason reason, List<String> addedDeskIds,
                         List<String> removedDeskIds, List<String> removedUserIds) {
        try {
            Boolean published = flightAssignmentPublisher.publish(
                    assignmentEventMapper.mapSubscriptionChange(
                            saved, reason, addedDeskIds, removedDeskIds, removedUserIds));
            if (!Boolean.TRUE.equals(published)) {
                log.warn("Assignment change event was not submitted for flightId={}, reason={}", saved.getFlightId(), reason);
            }
        } catch (RuntimeException exception) {
            log.error("Failed to publish assignment change event for flightId={}, reason={}", saved.getFlightId(), reason, exception);
        }
    }
}
