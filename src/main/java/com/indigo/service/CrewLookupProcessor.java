package com.indigo.service;

import com.indigo.client.CrewRosterClient;
import com.indigo.design.cor.ChainDecision;
import com.indigo.exception.CrewApiException;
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
    public static final String T_00_00_00_Z = "T00:00:00Z";
    public static final String T_23_59_59_Z = "T23:59:59Z";
    private final CrewRosterClient rosterClient;
    private final CrewEmailDecryptor decryptor;

    public ChainDecision process(CrewAssignmentContext context) {
        CrewLookupCriteria criteria = context.getLookupCriteria();
        String start = criteria.getDateOfOrigin() + T_00_00_00_Z;
        String end = criteria.getDateOfOrigin() + T_23_59_59_Z;

        CrewOnFlightResponse response = rosterClient.fetchCrewOnFlight(CrewOnFlightRequest.builder()
                .startDateTime(start).endDateTime(end)
                .flightNumber(criteria.getFlightNumber())
                .departureStation(criteria.getStartStation())
                .arrivalStation(criteria.getEndStation())
                .build());

        Set<String> crewIds = extractCrewIds(response, criteria.getFlightId());
        List<String> emails = crewIds.stream()
                .map(crewId -> fetchEmail(crewId, start, end))
                .toList();

        context.setCrewEmails(emails);

        if (emails.isEmpty()) {
            log.info("No crew emails resolved for flightId={}", criteria.getFlightId());
            return ChainDecision.STOP;
        }
        return ChainDecision.CONTINUE;
    }

    private Set<String> extractCrewIds(CrewOnFlightResponse response, String flightId) {
        Objects.requireNonNull(response, "Crew roster response is required");
        Set<String> crewIds = new LinkedHashSet<>();
        if (response.getFlight() == null || response.getFlight().isEmpty()) {
            log.warn("Crew roster returned no flights for flightId={}", flightId);
            return crewIds;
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
                crewIds.add(crew.getCrewId().trim());
            }
        }
        return crewIds;
    }

    private String fetchEmail(String crewId, String start, String end) {
        CrewDataByCrewIdResponse response;
        try {
            response = rosterClient.fetchCrewDataByCrewId(CrewDataByCrewIdRequest.builder()
                    .periodStart(start)
                    .periodEnd(end)
                    .iga(crewId)
                    .build());

        } catch (CrewApiException exception) {
            log.warn("Failed to fetch crew contact for crewId={}: {}", crewId, exception.getMessage());
            return null;
        }
        if (Objects.isNull(response) || Objects.isNull(response.getCrew())) {
            log.warn("No crew contact data returned for crewId={}", crewId);
            return null;
        }

        CrewDataByCrewIdResponse.Contact crewContact = response.getCrew().stream()
                .map(CrewDataByCrewIdResponse.Crew::getContacts)
                .filter(Objects::nonNull)
                .map(CrewDataByCrewIdResponse.Contacts::getContact)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(contact -> "email".equalsIgnoreCase(contact.getType())
                        && Integer.valueOf(1).equals(contact.getPriority()))
                .findFirst()
                .orElse(null);

        if (Objects.isNull(crewContact)) {
            log.warn("No priority 1 email contact found for crewId={}", crewId);
            return null;
        }
        return decryptAndValidate(crewContact, crewId);
    }

    private String decryptAndValidate(CrewDataByCrewIdResponse.Contact contact, String crewId) {
        String email = decryptor.decrypt(contact.getContact(), crewId);
        if (email == null || email.isBlank()) {
            log.warn("No usable decrypted email for crewId={}", crewId);
            return null;
        }
        return email.trim();
    }
}
