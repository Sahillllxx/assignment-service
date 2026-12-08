package com.indigo.model.master;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MasterCatalogDataRequest {
    private String version;
    private String source;
    private String created;
    private String periodStart;
    private String periodEnd;
}
