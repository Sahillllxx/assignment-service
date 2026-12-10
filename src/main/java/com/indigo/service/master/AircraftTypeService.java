package com.indigo.service.master;

import com.indigo.model.AircraftTypeMaster;
import com.indigo.repository.AircraftTypeMasterRepository;
import com.indigo.service.AircraftTypeMasterSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AircraftTypeService {

    private final AircraftTypeMasterRepository aircraftTypeMasterRepository;
    private final AircraftTypeMasterSyncService aircraftTypeSyncService;

    public List<AircraftTypeMaster> getAircraftTypes() {
        return aircraftTypeMasterRepository.findAllByOrderByIdAsc();
    }

    public void triggerSync() {
        log.info("Triggering aircraft type sync");
        aircraftTypeSyncService.sync();
    }
}
