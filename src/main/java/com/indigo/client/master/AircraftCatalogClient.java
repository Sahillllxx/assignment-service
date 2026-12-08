package com.indigo.client.master;

import com.indigo.model.master.AircraftMasterResponse;
import com.indigo.model.master.AircraftTypeMasterResponse;
import com.indigo.model.master.MasterCatalogDataRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "aircraftCatalog", url = "${converse.master-catalog.base-url}", configuration = MasterCatalogConfiguration.class)
public interface AircraftCatalogClient {

    @PostMapping("/jocawsmaster/api/v1/MasterCatalogData/AircraftRecordCatalogData")
    AircraftMasterResponse fetchAircraftRecords(@RequestHeader("Authorization") String authorization,
                                                @RequestHeader("user-key") String userKey,
                                                @RequestBody MasterCatalogDataRequest request);

    @PostMapping("/jocawsmaster/api/v1/MasterCatalogData/AircraftTypeCatalogData")
    AircraftTypeMasterResponse fetchAircraftTypes(@RequestHeader("Authorization") String authorization,
                                                  @RequestHeader("user-key") String userKey,
                                                  @RequestBody MasterCatalogDataRequest request);
}
