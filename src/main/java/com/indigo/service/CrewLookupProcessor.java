package com.indigo.service;

import com.indigo.config.CrewApiProperties;
import com.indigo.design.cor.ChainDecision;
import com.indigo.model.context.CrewAssignmentContext;
import com.indigo.model.crew.CrewDataByCrewIdRequest;
import com.indigo.model.crew.CrewDataByCrewIdResponse;
import com.indigo.model.crew.CrewLookupCriteria;
import com.indigo.model.crew.CrewOnFlightRequest;
import com.indigo.model.crew.CrewOnFlightResponse;
import com.indigo.security.CrewEmailDecryptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public final class CrewLookupProcessor {
    private final CrewApiProperties properties;
    private final CrewRosterClient rosterClient;
    private final CrewEmailDecryptor decryptor;

    public ChainDecision checkAvailability(CrewAssignmentContext context) {
        Objects.requireNonNull(context, "Crew assignment context is required");
        if (!properties.isEnabled()) {
            log.info("Crew assignment is disabled for flightId={}", context.getId());
            return ChainDecision.STOP;
        }
        if (!decryptor.isAvailable()) {
            log.warn("Crew email decryptor is unavailable for flightId={}", context.getId());
            return ChainDecision.STOP;
        }
        return ChainDecision.CONTINUE;
    }

    public ChainDecision process(CrewAssignmentContext context) {
        Objects.requireNonNull(context, "Crew assignment context is required");
        CrewLookupCriteria criteria = Objects.requireNonNull(context.getLookupCriteria(), "Crew lookup criteria is required");
        String start = criteria.getDateOfOrigin() + "T00:00:00Z";
        String end = criteria.getDateOfOrigin() + "T23:59:59Z";
        CrewOnFlightResponse response = rosterClient.fetchCrewOnFlight(CrewOnFlightRequest.builder()
                .startDateTime(start).endDateTime(end).flightNumber(criteria.getFlightNumber())
                .departureStation(criteria.getStartStation()).arrivalStation(criteria.getEndStation()).build());
        Set<String> crewIds = extractCrewIds(response, criteria.getFlightId());
        List<String> emails = new ArrayList<>();
        for (String crewId : crewIds) {
            String email = fetchEmail(crewId, start, end);
            if (email != null) {
                emails.add(email);
            }
        }
        context.setCrewEmails(emails);
        if (emails.isEmpty()) {
            log.info("No crew emails resolved for flightId={}", criteria.getFlightId());
            return ChainDecision.STOP;
        }
        return ChainDecision.CONTINUE;
    }

    private Set<String> extractCrewIds(CrewOnFlightResponse response, String flightId) {
        Objects.requireNonNull(response, "Crew roster response is required");
        Set<String> ids = new LinkedHashSet<>();
        if (response.getFlight() == null || response.getFlight().isEmpty()) {
            log.warn("Crew roster returned no flights for flightId={}", flightId);
            return ids;
        }
        for (CrewOnFlightResponse.Flight flight : response.getFlight()) {
            if (flight == null || flight.getAssignedCrew() == null || flight.getAssignedCrew().getCrew() == null) {
                continue;
            }
            for (CrewOnFlightResponse.CrewMember crew : flight.getAssignedCrew().getCrew()) {
                if (crew == null || crew.getCrewId() == null || crew.getCrewId().isBlank()) {
                    log.warn("Skipping crew entry without an ID for flightId={}", flightId);
                    continue;
                }
                ids.add(crew.getCrewId().trim());
            }
        }
        return ids;
    }

    private String fetchEmail(String crewId, String start, String end) {
        CrewDataByCrewIdResponse response;
        try {
            response = rosterClient.fetchCrewDataByCrewId(CrewDataByCrewIdRequest.builder()
                    .periodStart(start).periodEnd(end).iga(crewId).build());
        } catch (CrewApiException exception) {
            log.warn("Failed to fetch crew contact for crewId={}: {}", crewId, exception.getMessage());
            return null;
        }
        if (response == null || response.getCrew() == null) {
            log.warn("No crew contact data returned for crewId={}", crewId);
            return null;
        }
        for (CrewDataByCrewIdResponse.Crew crew : response.getCrew()) {
            if (crew == null || crew.getContacts() == null || crew.getContacts().getContact() == null) {
                continue;
            }
            for (CrewDataByCrewIdResponse.Contact contact : crew.getContacts().getContact()) {
                if (contact != null && "email".equalsIgnoreCase(contact.getType())
                        && Integer.valueOf(1).equals(contact.getPriority())) {
                    String email = decryptor.decrypt(contact.getContact(), crewId);
                    if (email == null || email.isBlank()) {
                        log.warn("No usable decrypted email for crewId={}", crewId);
                        return null;
                    }
                    return email.trim();
                }
            }
        }
        log.warn("No priority 1 email contact found for crewId={}", crewId);
        return null;
    }
}
