package com.indigo.mapper;

import com.indigo.model.AircraftMaster;
import com.indigo.model.master.AircraftMasterResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.indigo.util.MasterCatalogDateParser.endOfDayIfMidnight;
import static com.indigo.util.MasterCatalogDateParser.parse;

@Component
public class AircraftMasterMapper {
    private static final Pattern ZONE_PATTERN = Pattern.compile("aircraft_zone_set\\((.+)\\)");
    private static final String UNASSIGNED_ZONE = "UNASSIGNED";

    // Active aircraft grouped into one document per zone, aircraft sorted by regNo.
    public List<AircraftMaster> toZoneDocuments(List<AircraftMasterResponse.Aircraft> records, Instant now) {
        Map<String, List<AircraftMaster.AircraftSummary>> aircraftByZone = resolveActiveAircraft(records, now).values()
                .stream()
                .sorted(Comparator.comparing(ActiveAircraft::regNo))
                .collect(Collectors.groupingBy(ActiveAircraft::zone, TreeMap::new,
                        Collectors.mapping(ActiveAircraft::summary, Collectors.toList())));

        return aircraftByZone.entrySet().stream()
                .map(entry -> AircraftMaster.builder()
                        .id(entry.getKey())
                        .zone(entry.getKey())
                        .aircraftList(entry.getValue())
                        .aircraftCount(entry.getValue().size())
                        .lastSyncedOn(now)
                        .build())
                .toList();
    }

    // Same regNo can appear multiple times (past/future windows, other zones); keep one active record per regNo.
    private Map<String, ActiveAircraft> resolveActiveAircraft(List<AircraftMasterResponse.Aircraft> records, Instant now) {
        Map<String, ActiveAircraft> activeByRegNo = new HashMap<>();
        for (AircraftMasterResponse.Aircraft aircraft : records) {
            ActiveAircraft active = toActiveAircraft(aircraft, now);
            if (active != null) {
                activeByRegNo.merge(active.regNo(), active, this::pickPreferred);
            }
        }
        return activeByRegNo;
    }

    // Assigned zone beats UNASSIGNED; otherwise the later valid serviceStart wins, ties keep the existing record.
    private ActiveAircraft pickPreferred(ActiveAircraft existing, ActiveAircraft candidate) {
        boolean existingUnassigned = UNASSIGNED_ZONE.equals(existing.zone());
        boolean candidateUnassigned = UNASSIGNED_ZONE.equals(candidate.zone());
        if (existingUnassigned != candidateUnassigned) {
            return existingUnassigned ? candidate : existing;
        }
        if (candidate.serviceStart() == null) {
            return existing;
        }
        if (existing.serviceStart() == null) {
            return candidate;
        }
        return candidate.serviceStart().isAfter(existing.serviceStart()) ? candidate : existing;
    }

    // Missing or unparseable dates do not restrict the active window.
    private ActiveAircraft toActiveAircraft(AircraftMasterResponse.Aircraft aircraft, Instant now) {
        if (aircraft == null || !StringUtils.hasText(aircraft.getRegNo())) {
            return null;
        }
        Instant serviceStart = parse(aircraft.getServiceStart());
        Instant serviceEnd = endOfDayIfMidnight(parse(aircraft.getServiceEnd()));
        if ((serviceStart != null && now.isBefore(serviceStart)) || (serviceEnd != null && now.isAfter(serviceEnd))) {
            return null;
        }
        String regNo = aircraft.getRegNo().trim();
        AircraftMaster.AircraftSummary summary = AircraftMaster.AircraftSummary.builder()
                .regNo(regNo)
                .acType(aircraft.getAcType())
                .owner(aircraft.getOwner())
                .serviceStart(Objects.toString(aircraft.getServiceStart(), "").trim())
                .serviceEnd(Objects.toString(aircraft.getServiceEnd(), "").trim())
                .build();
        return new ActiveAircraft(regNo, normalizeZone(aircraft.getZone()), serviceStart, summary);
    }

    // "aircraft_zone_set(F)" -> "F", blank -> "UNASSIGNED"
    private String normalizeZone(String zone) {
        if (!StringUtils.hasText(zone)) {
            return UNASSIGNED_ZONE;
        }
        Matcher matcher = ZONE_PATTERN.matcher(zone.trim());
        return matcher.matches() ? matcher.group(1).trim() : zone.trim();
    }

    private record ActiveAircraft(String regNo, String zone, Instant serviceStart,
                                  AircraftMaster.AircraftSummary summary) {
    }
}
