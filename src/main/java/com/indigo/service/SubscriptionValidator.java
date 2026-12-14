package com.indigo.service;

import com.indigo.dto.FlightMemberRequest;
import com.indigo.dto.SubscriptionRequest;
import com.indigo.exception.InvalidSubscriptionRequestException;
import com.indigo.exception.UnauthorizedSessionException;
import com.indigo.model.AssignmentTarget;
import com.indigo.model.AssignmentTargetType;
import com.indigo.model.FlightRoomDocument;
import com.indigo.security.SessionActor;
import com.indigo.service.query.FlightRoomLookupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionValidator {

    private final FlightRoomLookupService flightRoomLookupService;

    public SessionActor requireActor(SessionActor actor) {
        if (actor == null) {
            log.error("Session actor is missing while processing subscription request");
            throw new UnauthorizedSessionException("Session actor is required");
        }
        return actor;
    }

    public String requireFlightId(SubscriptionRequest request) {
        return requireFlightId(request != null ? request.getFlightId() : null);
    }

    public String requireFlightId(SubscriptionRequest request, String fallbackFlightId) {
        String raw = request != null && request.getFlightId() != null ? request.getFlightId() : fallbackFlightId;
        return requireFlightId(raw);
    }

    public String requireFlightId(FlightMemberRequest request, String fallbackFlightId) {
        String raw = request != null && request.getFlightId() != null ? request.getFlightId() : fallbackFlightId;
        return requireFlightId(raw);
    }

    public String requireFlightId(String rawFlightId) {
        if (!StringUtils.hasText(rawFlightId)) {
            throw new InvalidSubscriptionRequestException("flightId is required");
        }
        return rawFlightId.trim();
    }

    public AssignmentTarget resolveActorTarget(SessionActor actor) {
        SessionActor validActor = requireActor(actor);
        AssignmentTargetType type = AssignmentTargetType.fromActor(validActor);
        return AssignmentTarget.builder()
                .assigneeId(type.normalizeId(validActor.getAssigneeId()))
                .assigneeType(type.name())
                .build();
    }

    public AssignmentTarget resolveMemberTarget(FlightMemberRequest request) {
        return resolveMemberTarget(
                request != null ? request.getAssigneeId() : null,
                request != null ? request.getAssigneeType() : null);
    }

    public AssignmentTarget resolveMemberTarget(FlightMemberRequest request,
                                                String fallbackAssigneeId,
                                                String fallbackAssigneeType) {
        String assigneeId = request != null && request.getAssigneeId() != null
                ? request.getAssigneeId() : fallbackAssigneeId;
        String assigneeType = request != null && request.getAssigneeType() != null
                ? request.getAssigneeType() : fallbackAssigneeType;
        return resolveMemberTarget(assigneeId, assigneeType);
    }

    public AssignmentTarget resolveMemberTarget(String rawAssigneeId, String rawAssigneeType) {
        AssignmentTargetType type = AssignmentTargetType.fromNullable(rawAssigneeType);
        return AssignmentTarget.builder()
                .assigneeId(type.normalizeId(rawAssigneeId))
                .assigneeType(type.name())
                .build();
    }

    public void ensureFlightSubscribable(String flightId) {
        FlightRoomDocument room = flightRoomLookupService.findByFlightId(flightId).orElse(null);
        if (room == null) {
            return;
        }
        if (isCancelledStatus(room.getFlightStatus()) || isCancelledStatus(room.getStatus())) {
            throw new InvalidSubscriptionRequestException("Cannot subscribe to cancelled flight: " + flightId);
        }
    }

    private boolean isCancelledStatus(String status) {
        return StringUtils.hasText(status)
                && ("CANCELLED".equalsIgnoreCase(status.trim()) || "CX".equalsIgnoreCase(status.trim()));
    }
}
