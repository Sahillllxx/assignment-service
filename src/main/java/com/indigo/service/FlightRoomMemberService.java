package com.indigo.service;

import com.indigo.client.UserServiceClient;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.dto.FlightRoomMembersResponse;
import com.indigo.dto.FlightRoomMembersResponse.MemberDesk;
import com.indigo.dto.FlightRoomMembersResponse.MemberUser;
import com.indigo.mapper.FlightRoomMemberMapper;
import com.indigo.model.AssignmentTargetType;
import com.indigo.model.FlightAssignment;
import com.indigo.model.FlightAssignment.AssignmentEntry;
import com.indigo.model.userservice.DeskLookupSummary;
import com.indigo.model.userservice.UserLookupSummary;
import com.indigo.repository.DeskAssignmentConfigRepository;
import com.indigo.repository.FlightAssignmentRepository;
import com.indigo.security.SessionActor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FlightRoomMemberService {

    private final FlightAssignmentRepository assignmentRepository;
    private final UserServiceClient userServiceClient;
    private final DeskAssignmentConfigRepository deskConfigRepository;
    private final SubscriptionValidator validator;
    private final FlightRoomMemberMapper memberMapper;

    public FlightRoomMembersResponse listFlightRoomMembers(SessionActor actor, String rawFlightId) {
        SessionActor validActor = validator.requireActor(actor);
        String flightId = validator.requireFlightId(rawFlightId);

        FlightAssignment assignment = assignmentRepository.findByFlightId(flightId).orElse(null);
        if (assignment == null) {
            return emptyResponse(flightId);
        }

        List<String> userEmails = distinctNormalizedIds(assignment.getAssignedUserIds(), AssignmentTargetType.USER);
        List<String> deskIds = distinctNormalizedIds(assignment.getAssignedDeskIds(), AssignmentTargetType.DESK);

        Map<String, UserLookupSummary> usersByEmail = memberMapper.indexUsers(
                userServiceClient.lookupUsers(userEmails, validActor.getSessionId()));
        Map<String, DeskLookupSummary> desksById = memberMapper.indexDesks(
                userServiceClient.lookupDesks(deskIds, validActor.getSessionId()));
        Map<String, DeskAssignmentConfig> deskConfigsById = loadMissingDeskConfigs(deskIds, desksById);

        List<AssignmentEntry> entries = assignment.getAssignments() != null ? assignment.getAssignments() : List.of();
        List<MemberUser> users = memberMapper.mapUsers(userEmails, usersByEmail, entries, validActor);
        List<MemberDesk> desks = memberMapper.mapDesks(deskIds, desksById, deskConfigsById, entries, validActor);

        return FlightRoomMembersResponse.builder()
                .flightId(flightId)
                .users(users)
                .desks(desks)
                .subDepartments(memberMapper.groupSubDepartments(users, desks))
                .build();
    }

    private Map<String, DeskAssignmentConfig> loadMissingDeskConfigs(List<String> deskIds,
                                                                     Map<String, DeskLookupSummary> desksById) {
        Map<String, DeskAssignmentConfig> fallbacks = new LinkedHashMap<>();
        for (String deskId : deskIds) {
            if (desksById.containsKey(deskId)) {
                continue;
            }
            deskConfigRepository.findByDeskIdAndIsDeletedFalse(deskId)
                    .ifPresent(config -> fallbacks.put(deskId, config));
        }
        return fallbacks;
    }

    private List<String> distinctNormalizedIds(List<String> rawIds, AssignmentTargetType type) {
        if (rawIds == null || rawIds.isEmpty()) {
            return List.of();
        }
        return rawIds.stream()
                .filter(StringUtils::hasText)
                .map(type::normalizeId)
                .distinct()
                .toList();
    }

    private FlightRoomMembersResponse emptyResponse(String flightId) {
        return FlightRoomMembersResponse.builder()
                .flightId(flightId)
                .users(List.of())
                .desks(List.of())
                .subDepartments(List.of())
                .build();
    }
}
