package com.indigo.security;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserContextResponse {
    private boolean success;
    private String message;
    private UserData data;
    private String error;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UserData {
        private String userId;
        private String name;
        private String mail;
        private String department;
        private String subDepartment;
        private String subDeptCode;
        private String userType;
        private Set<String> roles;
        private Set<String> permissions;
        private List<Object> modules;
        private String activeDeskId;
        private String activeDeskName;
    }
}
