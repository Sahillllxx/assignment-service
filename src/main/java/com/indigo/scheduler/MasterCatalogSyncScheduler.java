package com.indigo.scheduler;

import com.indigo.config.MasterCatalogApiProperties;
import com.indigo.service.AircraftMasterSyncService;
import com.indigo.service.AircraftTypeMasterSyncService;
import com.indigo.service.StationMasterSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MasterCatalogSyncScheduler {
    private final MasterCatalogApiProperties properties;
    private final StationMasterSyncService stationMasterSyncService;
    private final AircraftMasterSyncService aircraftMasterSyncService;
    private final AircraftTypeMasterSyncService aircraftTypeMasterSyncService;

    @Scheduled(cron = "${converse.master-catalog.station.sync-cron}", zone = "UTC")
    public void syncStations() {
        if (properties.getStation().isEnabled()) {
            stationMasterSyncService.sync();
        }
    }

    @Scheduled(cron = "${converse.master-catalog.aircraft.sync-cron}", zone = "UTC")
    public void syncAircraft() {
        if (properties.getAircraft().isEnabled()) {
            aircraftMasterSyncService.sync();
        }
    }

    @Scheduled(cron = "${converse.master-catalog.aircraft-type.sync-cron}", zone = "UTC")
    public void syncAircraftTypes() {
        if (properties.getAircraftType().isEnabled()) {
            aircraftTypeMasterSyncService.sync();
        }
    }
}
