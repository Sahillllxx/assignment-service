package com.indigo.model.userservice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Projection returned by user-service /api/v1/users/lookup. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserLookupSummary {
    private String id;
    private String displayName;
    private String mail;
    private String userPrincipalName;
    private String employeeId;
    private String deptCode;
    private String subDeptCode;
    private String subDeptName;
}
