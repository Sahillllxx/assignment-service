package com.indigo.service.master;

import com.indigo.model.StationMaster;
import com.indigo.repository.StationMasterRepository;
import com.indigo.service.StationMasterSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StationMasterService {

    private final StationMasterRepository repository;
    private final StationMasterSyncService stationMasterSyncService;

    public List<StationMaster> getStationMaster() {
        return repository.findAllByOrderByStationNameAsc();
    }

    public void triggerSync() {
        log.info("Triggering station master sync");
        stationMasterSyncService.sync();
    }
}

