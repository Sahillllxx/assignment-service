package com.indigo.service;

import com.indigo.adapters.context.FlightManagerAssignmentContext;
import com.indigo.adapters.context.FlightManagerAssignmentDiff;
import com.indigo.design.cor.ChainDecision;
import com.indigo.model.FlightAssignment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Slf4j
@Service
public final class FlightManagerAssignmentDiffService {

    public static final String USER = "USER";
    public static final String SYSTEM = "SYSTEM";

    public ChainDecision process(FlightManagerAssignmentContext context) {
        String email = Objects.requireNonNull(context.getFlightManagerEmail(), "Flight manager email is required");
        String flightId = context.getLookupCriteria().getFlightId();
        if (isAssigned(context.getExistingAssignment(), email)) {
            log.info("Flight manager {} is already assigned to flightId={}, only Redis user maps will be synced",
                    email, flightId);
            context.setFlightManagerAssignmentDiff(new FlightManagerAssignmentDiff(List.of(), List.of()));
            return ChainDecision.CONTINUE;
        }
        FlightAssignment.AssignmentEntry entry = FlightAssignment.AssignmentEntry.builder()
                .assigneeId(email)
                .type(USER)
                .source(SYSTEM)
                .assignedBy(SYSTEM)
                .assignedAt(Instant.now())
                .build();
        context.setFlightManagerAssignmentDiff(new FlightManagerAssignmentDiff(List.of(email), List.of(entry)));
        return ChainDecision.CONTINUE;
    }

    private boolean isAssigned(FlightAssignment assignment, String email) {
        if (assignment == null || assignment.getAssignedUserIds() == null) {
            return false;
        }
        String target = normalize(email);
        return assignment.getAssignedUserIds().stream()
                .filter(Objects::nonNull)
                .anyMatch(id -> normalize(id).equals(target));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
