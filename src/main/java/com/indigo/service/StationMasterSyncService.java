package com.indigo.service;

import com.indigo.client.master.StationMasterClient;
import com.indigo.config.MasterCatalogApiProperties;
import com.indigo.exception.MasterCatalogApiException;
import com.indigo.model.StationMaster;
import com.indigo.model.master.StationMasterRequest;
import com.indigo.model.master.StationMasterResponse;
import com.indigo.repository.StationMasterRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static com.indigo.constants.AuthConstants.BEARER;

@Slf4j
@Service
@RequiredArgsConstructor
public class StationMasterSyncService {
    private final MasterCatalogApiProperties properties;
    private final MasterCatalogTokenProvider tokenProvider;
    private final StationMasterClient client;
    private final StationMasterRepository repository;

    public void sync() {
        MasterCatalogApiProperties.CatalogProperties catalog = properties.getStation();
        if (!StringUtils.hasText(catalog.getUserKey())) {
            throw new MasterCatalogApiException("Station catalog user key is not configured");
        }
        String token = tokenProvider.getAccessToken(catalog.getScope());
        StationMasterResponse response = fetchStations(token, catalog.getUserKey().trim());

        List<StationMaster> stations = toDocuments(response, Instant.now());
        if (stations.isEmpty()) {
            log.warn("Station catalog returned no stations, station_master left unchanged");
            return;
        }
        repository.deleteAll();
        repository.saveAll(stations);
        log.info("Replaced station_master with {} stations", stations.size());
    }

    private StationMasterResponse fetchStations(String token, String userKey) {
        StationMasterRequest request = StationMasterRequest.builder().isActive(true).build();
        try {
            return client.fetchStations(BEARER + token, userKey, request);
        } catch (FeignException exception) {
            throw new MasterCatalogApiException("Station catalog request failed", exception.status(), exception);
        }
    }

    private List<StationMaster> toDocuments(StationMasterResponse response, Instant syncedOn) {
        if (response == null || response.getStationList() == null) {
            return List.of();
        }
        return response.getStationList().stream()
                .filter(Objects::nonNull)
                .filter(station -> StringUtils.hasText(station.getIata()))
                .map(station -> StationMaster.builder()
                        .id(station.getIata())
                        .stationName(station.getStationName())
                        .iata(station.getIata())
                        .icao(station.getIcao())
                        .country(station.getCountry())
                        .airportType(station.getAirportType())
                        .isActive(station.getIsActive())
                        .terminalMasterId(toTerminals(station.getTerminalMasterId()))
                        .lastSyncedOn(syncedOn)
                        .build())
                .toList();
    }

    private List<StationMaster.Terminal> toTerminals(List<StationMasterResponse.TerminalMaster> terminals) {
        if (terminals == null) {
            return List.of();
        }
        return terminals.stream()
                .filter(Objects::nonNull)
                .map(terminal -> StationMaster.Terminal.builder()
                        .terminalName(terminal.getTerminalName())
                        .isActive(terminal.getIsActive())
                        .build())
                .toList();
    }
}
