package com.indigo.client.master;

import com.indigo.model.master.StationMasterRequest;
import com.indigo.model.master.StationMasterResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "stationMaster", url = "${converse.master-catalog.base-url}", configuration = MasterCatalogConfiguration.class)
public interface StationMasterClient {

    @PostMapping("${converse.master-catalog.station.endpoint}")
    StationMasterResponse fetchStations(@RequestHeader("Authorization") String authorization,
                                        @RequestHeader("user-key") String userKey,
                                        @RequestBody StationMasterRequest request);
}
