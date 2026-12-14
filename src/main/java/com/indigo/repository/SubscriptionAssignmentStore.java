package com.indigo.repository;

import com.indigo.exception.AlreadySubscribedException;
import com.indigo.exception.FlightSubscriptionNotFoundException;
import com.indigo.exception.InvalidSubscriptionRequestException;
import com.indigo.exception.UnsubscribeNotAllowedException;
import com.indigo.model.AssignmentTarget;
import com.indigo.model.AssignmentTargetType;
import com.indigo.model.FlightAssignment;
import com.indigo.model.FlightAssignment.AssignmentEntry;
import com.indigo.security.SessionActor;
import com.indigo.util.AssignmentEntrySupport;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class SubscriptionAssignmentStore {

    private static final int MAX_REMOVE_RETRIES = 3;

    private final FlightAssignmentRepository assignmentRepository;
    private final MongoTemplate mongoTemplate;

    public List<String> findActiveFlightIds(AssignmentTarget target) {
        AssignmentTargetType type = target.targetType();
        List<FlightAssignment> assignments = mongoTemplate.find(
                Query.query(type.activeMembershipCriteria(target.getAssigneeId())),
                FlightAssignment.class);

        Set<String> flightIds = new LinkedHashSet<>();
        for (FlightAssignment assignment : assignments) {
            if (assignment != null && StringUtils.hasText(assignment.getFlightId())) {
                flightIds.add(assignment.getFlightId().trim());
            }
        }
        return List.copyOf(flightIds);
    }

    public FlightAssignment addTarget(String flightId, AssignmentTarget target, SessionActor actor) {
        Instant now = Instant.now();
        AssignmentEntry entry = AssignmentEntry.builder()
                .assigneeId(target.getAssigneeId())
                .type(target.getAssigneeType())
                .source(AssignmentEntrySupport.SOURCE_MANUAL)
                .assignedBy(actor.getAssigneeId())
                .assignedAt(now)
                .build();

        FlightAssignment existing = assignmentRepository.findByFlightId(flightId).orElse(null);
        if (existing != null) {
            ensureActiveAndNotSubscribed(existing, flightId, target);
            return atomicAddTarget(flightId, target, entry, now);
        }

        try {
            return mongoTemplate.insert(buildNewAssignment(flightId, target, entry, now));
        } catch (DuplicateKeyException duplicateKeyException) {
            return atomicAddTarget(flightId, target, entry, now);
        }
    }

    public RemovalResult removeOwnedManualTarget(String flightId, AssignmentTarget target, SessionActor actor) {
        for (int attempt = 0; attempt < MAX_REMOVE_RETRIES; attempt++) {
            RemovalResult result = tryRemoveOnce(flightId, target, actor);
            if (result != null) {
                return result;
            }
        }
        throw new IllegalStateException("Concurrent modification prevented removing assignment for flightId=" + flightId);
    }

    private RemovalResult tryRemoveOnce(String flightId, AssignmentTarget target, SessionActor actor) {
        FlightAssignment existing = assignmentRepository.findByFlightId(flightId)
                .orElseThrow(() -> new FlightSubscriptionNotFoundException(
                        "No assignment record found for flightId=" + flightId));

        if (!AssignmentEntrySupport.isCurrentlyAssigned(existing, target)) {
            throw new InvalidSubscriptionRequestException(
                    "Assignee is not currently assigned to flight " + flightId);
        }

        List<AssignmentEntry> currentEntries = existing.getAssignments() != null
                ? existing.getAssignments() : List.of();
        boolean hasOwnedManual = currentEntries.stream()
                .anyMatch(entry -> AssignmentEntrySupport.isOwnedManualEntry(entry, target, actor));
        if (!hasOwnedManual) {
            throw new UnsubscribeNotAllowedException(
                    "Only manual assignments added by the current actor can be removed");
        }

        List<AssignmentEntry> remainingEntries = currentEntries.stream()
                .filter(entry -> !AssignmentEntrySupport.isOwnedManualEntry(entry, target, actor))
                .toList();
        boolean stillAssignedByOtherSource = remainingEntries.stream()
                .anyMatch(entry -> AssignmentEntrySupport.matchesTarget(entry, target));

        AssignmentTargetType type = target.targetType();
        List<String> updatedTargetList = buildUpdatedTargetList(
                type.extractAssignedIds(existing), target, type, stillAssignedByOtherSource);

        FlightAssignment saved = mongoTemplate.findAndModify(
                Query.query(optimisticCriteria(flightId, existing.getUpdatedAt())),
                new Update()
                        .set("assignments", remainingEntries)
                        .set(type.getFieldName(), updatedTargetList)
                        .set("updatedAt", Instant.now()),
                FindAndModifyOptions.options().returnNew(true),
                FlightAssignment.class);

        return saved != null ? new RemovalResult(saved, stillAssignedByOtherSource) : null;
    }

    private FlightAssignment atomicAddTarget(String flightId, AssignmentTarget target,
                                             AssignmentEntry entry, Instant now) {
        AssignmentTargetType type = target.targetType();
        Criteria criteria = Criteria.where("flightId").is(flightId)
                .and("isActive").is(true)
                .andOperator(type.notAssignedCriteria(target.getAssigneeId()));

        Update update = new Update()
                .addToSet(type.getFieldName(), target.getAssigneeId())
                .push("assignments", entry)
                .set("updatedAt", now);

        FlightAssignment updated = mongoTemplate.findAndModify(
                Query.query(criteria),
                update,
                FindAndModifyOptions.options().returnNew(true),
                FlightAssignment.class);

        if (updated != null) {
            return updated;
        }

        FlightAssignment current = assignmentRepository.findByFlightId(flightId).orElse(null);
        if (current != null) {
            ensureActiveAndNotSubscribed(current, flightId, target);
        }
        throw new IllegalStateException("Failed to add subscription for flightId=" + flightId);
    }

    private void ensureActiveAndNotSubscribed(FlightAssignment assignment, String flightId, AssignmentTarget target) {
        if (!assignment.isActive()) {
            throw new InvalidSubscriptionRequestException("Cannot subscribe to an archived flight: " + flightId);
        }
        if (AssignmentEntrySupport.isCurrentlyAssigned(assignment, target)) {
            throw new AlreadySubscribedException("Already subscribed to flight " + flightId);
        }
    }

    private FlightAssignment buildNewAssignment(String flightId, AssignmentTarget target,
                                                AssignmentEntry entry, Instant now) {
        AssignmentTargetType type = target.targetType();
        List<String> deskIds = type == AssignmentTargetType.DESK ? List.of(target.getAssigneeId()) : List.of();
        List<String> userIds = type == AssignmentTargetType.USER ? List.of(target.getAssigneeId()) : List.of();
        return FlightAssignment.builder()
                .flightId(flightId)
                .assignedDeskIds(new ArrayList<>(deskIds))
                .assignedUserIds(new ArrayList<>(userIds))
                .assignments(new ArrayList<>(List.of(entry)))
                .isActive(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private List<String> buildUpdatedTargetList(List<String> current,
                                                AssignmentTarget target,
                                                AssignmentTargetType type,
                                                boolean stillAssignedByOtherSource) {
        List<String> updated = new ArrayList<>(current);
        if (!stillAssignedByOtherSource) {
            updated.removeIf(id -> type.matches(id, target.getAssigneeId()));
        }
        return updated;
    }

    private Criteria optimisticCriteria(String flightId, Instant updatedAt) {
        Criteria criteria = Criteria.where("flightId").is(flightId);
        return updatedAt != null ? criteria.and("updatedAt").is(updatedAt) : criteria.and("updatedAt").isNull();
    }

    public record RemovalResult(FlightAssignment savedAssignment, boolean stillAssignedByOtherSource) {
    }
}
