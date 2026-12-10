package com.indigo.controller;

import com.indigo.dto.CommonResponse;
import com.indigo.model.AircraftTypeMaster;
import com.indigo.service.master.AircraftTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aircraft-types")
@RequiredArgsConstructor
public class AircraftTypeMasterController {

    private final AircraftTypeService aircraftTypeService;

    @GetMapping
    public CommonResponse<List<AircraftTypeMaster>> getAircraftTypes() {
        List<AircraftTypeMaster> aircraftTypeList = aircraftTypeService.getAircraftTypes();
        return CommonResponse.success(aircraftTypeList, "Fetched aircraft types successfully");
    }

    @PostMapping("/sync")
    public CommonResponse<String> triggerSync() {
        aircraftTypeService.triggerSync();
        return CommonResponse.success("Aircraft type sync triggered successfully", "Sync initiated");
    }
}