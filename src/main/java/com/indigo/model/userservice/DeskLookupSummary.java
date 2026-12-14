package com.indigo.model.userservice;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Projection returned by user-service /api/v1/desks/lookup. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeskLookupSummary {
    @JsonAlias({"id", "deskId"})
    private String deskId;
    @JsonAlias({"deskName", "name"})
    private String deskName;
    @JsonAlias({"subDeptCode", "subDepartmentId"})
    private String subDeptCode;
    private String subDeptName;
    private boolean occupied;
    private String occupantName;
    private String occupantMail;
}
