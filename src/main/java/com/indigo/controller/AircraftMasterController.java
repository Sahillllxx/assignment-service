package com.indigo.controller;

import com.indigo.dto.CommonResponse;
import com.indigo.model.AircraftMaster;
import com.indigo.service.master.AircraftMasterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aircraft-master")
@RequiredArgsConstructor
public class AircraftMasterController {

    private final AircraftMasterService aircraftMasterService;

    @GetMapping
    public CommonResponse<List<AircraftMaster>> getAircraftMaster() {
        List<AircraftMaster> masterData = aircraftMasterService.getAircraftMaster();
        return CommonResponse.success(masterData, "Fetched aircraft master read model successfully");
    }

    @PostMapping("/sync")
    public CommonResponse<String> triggerSync() {
        aircraftMasterService.triggerSync();
        return CommonResponse.success("Aircraft master sync triggered successfully", "Sync initiated");
    }
}