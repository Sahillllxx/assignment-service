package com.indigo.service;

import com.indigo.design.cor.ChainDecision;
import com.indigo.model.FlightAssignment;
import com.indigo.adapters.context.CrewAssignmentContext;
import com.indigo.adapters.context.CrewAssignmentDiff;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Service
public final class CrewAssignmentDiffService {

    public static final String USER = "USER";
    public static final String SYSTEM = "SYSTEM";

    public ChainDecision process(CrewAssignmentContext context) {
        List<String> emails = Objects.requireNonNull(context.getCrewEmails(), "Crew emails are required");
        Set<String> existing = existingUserIds(context.getExistingAssignment());
        List<String> addedUsers = new ArrayList<>();
        List<FlightAssignment.AssignmentEntry> addedEntries = new ArrayList<>();
        for (String email : emails) {
            if (email == null || email.isBlank()) {
                throw new IllegalArgumentException("Crew emails must not contain null or blank values");
            }
            String trimmedEmail = email.trim();
            if (existing.add(normalize(trimmedEmail))) {
                addedUsers.add(trimmedEmail);
                addedEntries.add(FlightAssignment.AssignmentEntry.builder()
                        .assigneeId(trimmedEmail)
                        .type(USER)
                        .source(SYSTEM)
                        .assignedBy(SYSTEM)
                        .assignedAt(Instant.now())
                        .build());
            }
        }
        context.setCrewAssignmentDiff(new CrewAssignmentDiff(List.copyOf(addedUsers), List.copyOf(addedEntries)));
        if (addedUsers.isEmpty()) {
            log.info("No new crew assignments for flightId={}, only Redis user maps will be synced",
                    context.getLookupCriteria().getFlightId());
        }
        return ChainDecision.CONTINUE;
    }

    private Set<String> existingUserIds(FlightAssignment assignment) {
        Set<String> userIds = new HashSet<>();
        if (assignment == null || assignment.getAssignedUserIds() == null) {
            return userIds;
        }
        for (String id : assignment.getAssignedUserIds()) {
            if (id != null && !id.isBlank()) {
                userIds.add(normalize(id));
            }
        }
        return userIds;
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
