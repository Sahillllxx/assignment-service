package com.indigo.util;

import com.indigo.model.AssignmentTarget;
import com.indigo.model.AssignmentTargetType;
import com.indigo.model.FlightAssignment;
import com.indigo.model.FlightAssignment.AssignmentEntry;
import com.indigo.security.SessionActor;
import org.springframework.util.StringUtils;

import java.util.List;

public final class AssignmentEntrySupport {

    public static final String SOURCE_MANUAL = "MANUAL";
    public static final String SOURCE_SYSTEM = "SYSTEM";

    private AssignmentEntrySupport() {
    }

    public static boolean isCurrentlyAssigned(FlightAssignment assignment, AssignmentTarget target) {
        if (assignment == null || target == null) {
            return false;
        }
        AssignmentTargetType type = target.targetType();
        return type.extractAssignedIds(assignment).stream()
                .anyMatch(id -> type.matches(id, target.getAssigneeId()));
    }

    public static boolean isOwnedManualEntry(AssignmentEntry entry, AssignmentTarget target, SessionActor actor) {
        if (entry == null || !SOURCE_MANUAL.equalsIgnoreCase(entry.getSource())) {
            return false;
        }
        AssignmentTargetType actorType = AssignmentTargetType.fromActor(actor);
        return matchesTarget(entry, target)
                && StringUtils.hasText(entry.getAssignedBy())
                && actorType.matches(entry.getAssignedBy(), actor.getAssigneeId());
    }

    public static boolean matchesTarget(AssignmentEntry entry, AssignmentTarget target) {
        if (entry == null || target == null || !StringUtils.hasText(entry.getType())) {
            return false;
        }
        AssignmentTargetType targetType = target.targetType();
        return targetType.name().equalsIgnoreCase(entry.getType().trim())
                && targetType.matches(entry.getAssigneeId(), target.getAssigneeId());
    }

    public static List<AssignmentEntry> findMatchingEntries(List<AssignmentEntry> entries,
                                                            String assigneeId,
                                                            AssignmentTargetType type) {
        if (entries == null || entries.isEmpty()) {
            return List.of();
        }
        AssignmentTarget target = AssignmentTarget.builder()
                .assigneeId(assigneeId)
                .assigneeType(type.name())
                .build();
        return entries.stream()
                .filter(entry -> matchesTarget(entry, target))
                .toList();
    }

    public static AssignmentEntry selectPrimaryEntry(List<AssignmentEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return null;
        }
        return entries.stream()
                .filter(entry -> SOURCE_SYSTEM.equalsIgnoreCase(entry.getSource()))
                .findFirst()
                .orElse(entries.get(0));
    }

    public static boolean hasOwnedManualEntry(List<AssignmentEntry> entries, SessionActor actor) {
        if (entries == null || entries.isEmpty() || actor == null) {
            return false;
        }
        AssignmentTargetType actorType = AssignmentTargetType.fromActor(actor);
        return entries.stream().anyMatch(entry ->
                SOURCE_MANUAL.equalsIgnoreCase(entry.getSource())
                        && actorType.matches(entry.getAssignedBy(), actor.getAssigneeId()));
    }
}
