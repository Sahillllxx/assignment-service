package com.indigo.service;

import com.indigo.client.master.AircraftCatalogClient;
import com.indigo.config.MasterCatalogApiProperties;
import com.indigo.exception.MasterCatalogApiException;
import com.indigo.model.AircraftTypeMaster;
import com.indigo.model.master.AircraftTypeMasterResponse;
import com.indigo.model.master.MasterCatalogDataRequest;
import com.indigo.repository.AircraftTypeMasterRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

import static com.indigo.constants.AuthConstants.BEARER;
import static com.indigo.constants.MasterCatalogConstants.CATALOG_DATE_FORMAT;
import static com.indigo.constants.MasterCatalogConstants.CATALOG_SOURCE;
import static com.indigo.constants.MasterCatalogConstants.CATALOG_VERSION;

@Slf4j
@Service
@RequiredArgsConstructor
public class AircraftTypeMasterSyncService {
    private final MasterCatalogApiProperties properties;
    private final MasterCatalogTokenProvider tokenProvider;
    private final AircraftCatalogClient client;
    private final AircraftTypeMasterRepository repository;

    public void sync() {
        MasterCatalogApiProperties.CatalogProperties catalog = properties.getAircraftType();
        if (!StringUtils.hasText(catalog.getUserKey())) {
            throw new MasterCatalogApiException("Aircraft type catalog user key is not configured");
        }
        String token = tokenProvider.getAccessToken(catalog.getScope());
        AircraftTypeMasterResponse response = fetchAircraftTypes(token, catalog.getUserKey().trim());

        List<AircraftTypeMaster> aircraftTypes = toDocuments(response);
        if (aircraftTypes.isEmpty()) {
            log.warn("Aircraft type catalog returned no aircraft types, aircraft_types left unchanged");
            return;
        }
        repository.deleteAll();
        repository.saveAll(aircraftTypes);
        log.info("Replaced aircraft_types with {} aircraft types", aircraftTypes.size());
    }

    private AircraftTypeMasterResponse fetchAircraftTypes(String token, String userKey) {
        try {
            return client.fetchAircraftTypes(BEARER + token, userKey, buildRequest());
        } catch (FeignException exception) {
            throw new MasterCatalogApiException("Aircraft type catalog request failed", exception.status(), exception);
        }
    }

    private MasterCatalogDataRequest buildRequest() {
        Instant now = Instant.now();
        LocalDate today = LocalDate.ofInstant(now, ZoneOffset.UTC);
        return MasterCatalogDataRequest.builder()
                .version(CATALOG_VERSION)
                .source(CATALOG_SOURCE)
                .created(CATALOG_DATE_FORMAT.format(now))
                .periodStart(CATALOG_DATE_FORMAT.format(today.atStartOfDay().toInstant(ZoneOffset.UTC)))
                .periodEnd(CATALOG_DATE_FORMAT.format(today.atTime(LocalTime.of(23, 59)).toInstant(ZoneOffset.UTC)))
                .build();
    }

    private List<AircraftTypeMaster> toDocuments(AircraftTypeMasterResponse response) {
        if (response == null || response.getAircraftTypes() == null || response.getAircraftTypes().getAcType() == null) {
            return List.of();
        }
        return response.getAircraftTypes().getAcType().stream()
                .filter(Objects::nonNull)
                .filter(type -> StringUtils.hasText(type.getId()))
                .map(type -> AircraftTypeMaster.builder()
                        .id(type.getId())
                        .name(type.getName())
                        .iata(type.getIata())
                        .icao(type.getIcao())
                        .aims(type.getAims())
                        .build())
                .toList();
    }
}
