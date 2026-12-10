package com.indigo.service;

import com.indigo.client.master.AircraftCatalogClient;
import com.indigo.config.MasterCatalogApiProperties;
import com.indigo.exception.MasterCatalogApiException;
import com.indigo.mapper.AircraftMasterMapper;
import com.indigo.model.AircraftMaster;
import com.indigo.model.master.AircraftMasterResponse;
import com.indigo.model.master.MasterCatalogDataRequest;
import com.indigo.repository.AircraftMasterRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.indigo.constants.AuthConstants.BEARER;
import static com.indigo.constants.MasterCatalogConstants.CATALOG_DATE_FORMAT;
import static com.indigo.constants.MasterCatalogConstants.CATALOG_SOURCE;
import static com.indigo.constants.MasterCatalogConstants.CATALOG_VERSION;

@Slf4j
@Service
@RequiredArgsConstructor
public class AircraftMasterSyncService {
    private final MasterCatalogApiProperties properties;
    private final MasterCatalogTokenProvider tokenProvider;
    private final AircraftCatalogClient client;
    private final AircraftMasterRepository repository;
    private final AircraftMasterMapper mapper;

    public void sync() {
        MasterCatalogApiProperties.CatalogProperties catalog = properties.getAircraft();
        if (!StringUtils.hasText(catalog.getUserKey())) {
            throw new MasterCatalogApiException("Aircraft catalog user key is not configured");
        }
        String token = tokenProvider.getAccessToken(catalog.getScope());
        Instant now = Instant.now();
        List<AircraftMasterResponse.Aircraft> records =
                extractRecords(fetchAircraft(token, catalog.getUserKey().trim(), now));
        if (records.isEmpty()) {
            log.warn("Aircraft catalog returned no aircraft records, aircraft_master left unchanged");
            return;
        }

        List<AircraftMaster> zones = new ArrayList<>(mapper.toZoneDocuments(records, now));
        zones.addAll(emptyStaleZones(zones, now));
        repository.saveAll(zones);
        log.info("Aircraft master sync completed: {} zones saved", zones.size());
    }

    private AircraftMasterResponse fetchAircraft(String token, String userKey, Instant now) {
        try {
            return client.fetchAircraftRecords(BEARER + token, userKey, buildRequest(now));
        } catch (FeignException exception) {
            throw new MasterCatalogApiException("Aircraft catalog request failed", exception.status(), exception);
        }
    }

    private MasterCatalogDataRequest buildRequest(Instant now) {
        LocalDate today = LocalDate.ofInstant(now, ZoneOffset.UTC);
        return MasterCatalogDataRequest.builder()
                .version(CATALOG_VERSION)
                .source(CATALOG_SOURCE)
                .created(CATALOG_DATE_FORMAT.format(now))
                .periodStart(CATALOG_DATE_FORMAT.format(today.atStartOfDay().toInstant(ZoneOffset.UTC)))
                .periodEnd(CATALOG_DATE_FORMAT.format(today.atTime(LocalTime.of(23, 59)).toInstant(ZoneOffset.UTC)))
                .build();
    }

    private List<AircraftMasterResponse.Aircraft> extractRecords(AircraftMasterResponse response) {
        if (response == null || response.getAircraftRecords() == null
                || response.getAircraftRecords().getAircraft() == null) {
            return List.of();
        }
        return response.getAircraftRecords().getAircraft();
    }

    // Zones already in the DB but without active aircraft in this sync are kept, with an empty list.
    private List<AircraftMaster> emptyStaleZones(List<AircraftMaster> activeZones, Instant now) {
        Set<String> activeZoneIds = activeZones.stream().map(AircraftMaster::getId).collect(Collectors.toSet());
        List<AircraftMaster> staleZones = repository.findAll().stream()
                .filter(zone -> !activeZoneIds.contains(zone.getId()))
                .toList();
        staleZones.forEach(zone -> {
            zone.setAircraftList(List.of());
            zone.setAircraftCount(0);
            zone.setLastSyncedOn(now);
        });
        return staleZones;
    }
}
