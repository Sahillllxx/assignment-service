package com.indigo.service;

import com.indigo.dto.FlightMemberRequest;
import com.indigo.dto.MySubscriptionsResponse;
import com.indigo.dto.SubscriptionRequest;
import com.indigo.dto.SubscriptionResponse;
import com.indigo.model.AssignmentTarget;
import com.indigo.model.FlightAssignment;
import com.indigo.model.event.AssignmentUpdateReason;
import com.indigo.repository.SubscriptionAssignmentStore;
import com.indigo.repository.SubscriptionAssignmentStore.RemovalResult;
import com.indigo.security.SessionActor;
import com.indigo.util.AssignmentEntrySupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightSubscriptionService {

    private final SubscriptionValidator validator;
    private final SubscriptionAssignmentStore assignmentStore;
    private final AssignmentChangeNotifier changeNotifier;

    public SubscriptionResponse subscribe(SessionActor actor, SubscriptionRequest request) {
        String flightId = validator.requireFlightId(request);
        AssignmentTarget target = validator.resolveActorTarget(actor);
        return addSubscription(actor, flightId, target, AssignmentUpdateReason.MANUAL_SUBSCRIBE);
    }

    public SubscriptionResponse unsubscribe(SessionActor actor, SubscriptionRequest request, String flightId) {
        String resolvedFlightId = validator.requireFlightId(request, flightId);
        AssignmentTarget target = validator.resolveActorTarget(actor);
        return removeSubscription(actor, resolvedFlightId, target, AssignmentUpdateReason.MANUAL_UNSUBSCRIBE);
    }

    public MySubscriptionsResponse listMySubscriptions(SessionActor actor) {
        AssignmentTarget target = validator.resolveActorTarget(actor);
        List<String> flightIds = assignmentStore.findActiveFlightIds(target);
        return MySubscriptionsResponse.builder()
                .assigneeId(target.getAssigneeId())
                .assigneeType(target.getAssigneeType())
                .subscribedFlightIds(flightIds)
                .build();
    }

    public SubscriptionResponse addMember(SessionActor actor, FlightMemberRequest request) {
        String flightId = validator.requireFlightId(request, null);
        AssignmentTarget target = validator.resolveMemberTarget(request);
        return addSubscription(actor, flightId, target, AssignmentUpdateReason.MEMBER_ADDED);
    }

    public SubscriptionResponse removeMember(SessionActor actor, FlightMemberRequest request, String flightId,
                                             String assigneeId, String assigneeType) {
        String resolvedFlightId = validator.requireFlightId(request, flightId);
        AssignmentTarget target = validator.resolveMemberTarget(request, assigneeId, assigneeType);
        return removeSubscription(actor, resolvedFlightId, target, AssignmentUpdateReason.MEMBER_REMOVED);
    }

    private SubscriptionResponse addSubscription(SessionActor actor, String flightId,
                                                 AssignmentTarget target, AssignmentUpdateReason reason) {
        SessionActor validActor = validator.requireActor(actor);
        validator.ensureFlightSubscribable(flightId);
        FlightAssignment saved = assignmentStore.addTarget(flightId, target, validActor);
        changeNotifier.notifyAdded(saved, target, reason);
        return buildResponse(flightId, target, true, true);
    }

    private SubscriptionResponse removeSubscription(SessionActor actor, String flightId,
                                                    AssignmentTarget target, AssignmentUpdateReason reason) {
        SessionActor validActor = validator.requireActor(actor);
        RemovalResult result = assignmentStore.removeOwnedManualTarget(flightId, target, validActor);
        changeNotifier.notifyRemoved(result.savedAssignment(), target, result.stillAssignedByOtherSource(), reason);
        return buildResponse(flightId, target, result.stillAssignedByOtherSource(), false);
    }

    private SubscriptionResponse buildResponse(String flightId, AssignmentTarget target, boolean subscribed,
                                               boolean canUnsubscribe) {
        return SubscriptionResponse.builder()
                .flightId(flightId)
                .assigneeId(target.getAssigneeId())
                .assigneeType(target.getAssigneeType())
                .source(AssignmentEntrySupport.SOURCE_MANUAL)
                .subscribed(subscribed)
                .canUnsubscribe(canUnsubscribe)
                .build();
    }
}
