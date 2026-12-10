package com.indigo.service.master;

import com.indigo.model.AircraftMaster;
import com.indigo.repository.AircraftMasterRepository;
import com.indigo.service.AircraftMasterSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AircraftMasterService {

    private final AircraftMasterRepository repository;
    private final AircraftMasterSyncService aircraftMasterSyncService;

    public List<AircraftMaster> getAircraftMaster() {
        return repository.findAllByOrderByZoneAsc();
    }

    public void triggerSync() {
        log.info("Triggering aircraft master sync");
        aircraftMasterSyncService.sync();
    }
}
