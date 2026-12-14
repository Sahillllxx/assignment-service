package com.indigo.model;

import com.indigo.exception.InvalidSubscriptionRequestException;
import com.indigo.security.SessionActor;
import com.indigo.service.cache.AssignmentCacheService;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public enum AssignmentTargetType {
    USER("assignedUserIds") {
        @Override
        public String normalizeId(String rawId) {
            return requireNonBlank(rawId).toLowerCase(Locale.ROOT);
        }

        @Override
        public boolean matches(String left, String right) {
            return StringUtils.hasText(left) && StringUtils.hasText(right)
                    && left.trim().equalsIgnoreCase(right.trim());
        }

        @Override
        public List<String> extractAssignedIds(FlightAssignment assignment) {
            return assignment != null && assignment.getAssignedUserIds() != null
                    ? assignment.getAssignedUserIds() : List.of();
        }

        @Override
        public Criteria activeMembershipCriteria(String targetId) {
            return Criteria.where("isActive").is(true)
                    .and(getFieldName()).regex(caseInsensitiveExactRegex(targetId), "i");
        }

        @Override
        public Criteria notAssignedCriteria(String targetId) {
            return Criteria.where(getFieldName()).not().regex(caseInsensitiveExactRegex(targetId), "i");
        }

        @Override
        public void syncCache(AssignmentCacheService cacheService, String flightId,
                              FlightAssignment saved, List<String> removedIds) {
            cacheService.syncUserSubscriptionChange(flightId, saved, removedIds);
        }

        @Override
        public List<String> addedDesks(String targetId) {
            return List.of();
        }

        @Override
        public List<String> removedDesks(String targetId) {
            return List.of();
        }

        @Override
        public List<String> removedUsers(String targetId) {
            return List.of(targetId);
        }
    },
    DESK("assignedDeskIds") {
        @Override
        public String normalizeId(String rawId) {
            return requireNonBlank(rawId);
        }

        @Override
        public boolean matches(String left, String right) {
            return StringUtils.hasText(left) && StringUtils.hasText(right)
                    && left.trim().equals(right.trim());
        }

        @Override
        public List<String> extractAssignedIds(FlightAssignment assignment) {
            return assignment != null && assignment.getAssignedDeskIds() != null
                    ? assignment.getAssignedDeskIds() : List.of();
        }

        @Override
        public Criteria activeMembershipCriteria(String targetId) {
            return Criteria.where("isActive").is(true).and(getFieldName()).is(targetId);
        }

        @Override
        public Criteria notAssignedCriteria(String targetId) {
            return Criteria.where(getFieldName()).ne(targetId);
        }

        @Override
        public void syncCache(AssignmentCacheService cacheService, String flightId,
                              FlightAssignment saved, List<String> removedIds) {
            cacheService.syncDeskSubscriptionChange(flightId, saved, removedIds);
        }

        @Override
        public List<String> addedDesks(String targetId) {
            return List.of(targetId);
        }

        @Override
        public List<String> removedDesks(String targetId) {
            return List.of(targetId);
        }

        @Override
        public List<String> removedUsers(String targetId) {
            return List.of();
        }
    };

    private final String fieldName;

    AssignmentTargetType(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public abstract String normalizeId(String rawId);

    public abstract boolean matches(String left, String right);

    public abstract List<String> extractAssignedIds(FlightAssignment assignment);

    public abstract Criteria activeMembershipCriteria(String targetId);

    public abstract Criteria notAssignedCriteria(String targetId);

    public abstract void syncCache(AssignmentCacheService cacheService, String flightId,
                                  FlightAssignment saved, List<String> removedIds);

    public abstract List<String> addedDesks(String targetId);

    public abstract List<String> removedDesks(String targetId);

    public abstract List<String> removedUsers(String targetId);

    public static AssignmentTargetType fromNullable(String rawType) {
        if (!StringUtils.hasText(rawType)) {
            return USER;
        }
        String normalized = rawType.trim().toUpperCase(Locale.ROOT);
        if ("USER".equals(normalized)) {
            return USER;
        }
        if ("DESK".equals(normalized)) {
            return DESK;
        }
        throw new InvalidSubscriptionRequestException("assigneeType must be USER or DESK");
    }

    public static AssignmentTargetType fromActor(SessionActor actor) {
        return fromNullable(actor != null ? actor.getAssigneeType() : null);
    }

    private static String requireNonBlank(String rawId) {
        if (!StringUtils.hasText(rawId)) {
            throw new InvalidSubscriptionRequestException("assigneeId is required");
        }
        return rawId.trim();
    }

    private static String caseInsensitiveExactRegex(String value) {
        return "^" + Pattern.quote(value.trim()) + "$";
    }
}
