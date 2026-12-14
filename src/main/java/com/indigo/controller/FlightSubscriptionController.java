package com.indigo.controller;

import com.indigo.dto.CommonResponse;
import com.indigo.dto.FlightMemberRequest;
import com.indigo.dto.FlightRoomMembersResponse;
import com.indigo.dto.MySubscriptionsResponse;
import com.indigo.dto.SubscriptionRequest;
import com.indigo.dto.SubscriptionResponse;
import com.indigo.security.SessionActor;
import com.indigo.service.FlightRoomMemberService;
import com.indigo.service.FlightSubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
public class FlightSubscriptionController {

    private final FlightSubscriptionService subscriptionService;
    private final FlightRoomMemberService memberService;

    @PostMapping("/subscribe")
    public CommonResponse<SubscriptionResponse> subscribe(SessionActor actor,
                                                          @RequestBody(required = false) SubscriptionRequest request) {
        return CommonResponse.success(subscriptionService.subscribe(actor, request),
                "Subscribed to flight successfully");
    }

    @DeleteMapping("/unsubscribe")
    public CommonResponse<SubscriptionResponse> unsubscribe(SessionActor actor,
                                                            @RequestBody(required = false) SubscriptionRequest request,
                                                            @RequestParam(required = false) String flightId) {
        return CommonResponse.success(subscriptionService.unsubscribe(actor, request, flightId),
                "Unsubscribed from flight successfully");
    }

    @GetMapping("/me/subscriptions")
    public CommonResponse<MySubscriptionsResponse> mySubscriptions(SessionActor actor) {
        return CommonResponse.success(subscriptionService.listMySubscriptions(actor),
                "Fetched subscribed flights");
    }

    @GetMapping("/flights/{flightId}/members")
    public CommonResponse<FlightRoomMembersResponse> listMembers(SessionActor actor,
                                                                 @PathVariable String flightId) {
        return CommonResponse.success(memberService.listFlightRoomMembers(actor, flightId),
                "Fetched flight room members");
    }

    @PostMapping("/members")
    public CommonResponse<SubscriptionResponse> addMember(SessionActor actor,
                                                          @RequestBody(required = false) FlightMemberRequest request) {
        return CommonResponse.success(subscriptionService.addMember(actor, request),
                "Member added to flight successfully");
    }

    @DeleteMapping("/members")
    public CommonResponse<SubscriptionResponse> removeMember(SessionActor actor,
                                                             @RequestBody(required = false) FlightMemberRequest request,
                                                             @RequestParam(required = false) String flightId,
                                                             @RequestParam(required = false) String assigneeId,
                                                             @RequestParam(required = false) String assigneeType) {
        return CommonResponse.success(subscriptionService.removeMember(actor, request, flightId, assigneeId, assigneeType),
                "Member removed from flight successfully");
    }
}
