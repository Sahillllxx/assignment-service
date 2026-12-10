package com.indigo.client.master;

import com.indigo.model.master.MasterCatalogTokenRequest;
import com.indigo.model.master.MasterCatalogTokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "masterCatalogToken", url = "${converse.master-catalog.token-url}", configuration = MasterCatalogTokenConfiguration.class)
public interface MasterCatalogTokenClient {

    @PostMapping(consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    MasterCatalogTokenResponse acquireToken(@RequestBody MasterCatalogTokenRequest request);
}
