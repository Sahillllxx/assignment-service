package com.indigo.model.master;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MasterCatalogTokenRequest {
    private String clientId;
    private String clientSecret;
    private String scope;
    private String grantType;
}
