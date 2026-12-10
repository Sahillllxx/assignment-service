package com.indigo.controller;

import com.indigo.dto.CommonResponse;
import com.indigo.model.StationMaster;
import com.indigo.service.master.StationMasterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/station-master")
@RequiredArgsConstructor
public class StationMasterController {

    private final StationMasterService stationMasterService;

    @GetMapping
    public CommonResponse<List<StationMaster>> getStationMaster() {
        List<StationMaster> masterData = stationMasterService.getStationMaster();
        return CommonResponse.success(masterData, "Fetched station master read model successfully");
    }

    @PostMapping("/sync")
    public CommonResponse<String> triggerSync() {
        stationMasterService.triggerSync();
        return CommonResponse.success("Station master sync triggered successfully", "Sync initiated");
    }
}