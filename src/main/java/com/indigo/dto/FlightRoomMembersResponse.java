package com.indigo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Everyone currently assigned to a flight room, resolved into displayable
 * identities and grouped by sub-department for mention support.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightRoomMembersResponse {

    private String flightId;
    private List<MemberUser> users;
    private List<MemberDesk> desks;
    private List<SubDepartmentGroup> subDepartments;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberUser {
        /** Email, the canonical identity used for assignments and mentions. */
        private String assigneeId;
        private String userId;
        private String displayName;
        private String mail;
        private String subDeptCode;
        private String subDeptName;
        private String source;
        private String assignedBy;
        private Instant assignedAt;
        /** True when the requesting actor added this member and may remove it. */
        private boolean removable;
        /** True when user exists in Directory DB (present & active). */
        @Builder.Default
        private boolean isPresent = true;
        /** True when user can be tagged/mentioned in chat. */
        @Builder.Default
        private boolean isTaggable = true;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberDesk {
        private String assigneeId;
        private String deskId;
        private String deskName;
        private String subDeptCode;
        private String subDeptName;
        private boolean occupied;
        private String occupantName;
        private String occupantMail;
        private String source;
        private String assignedBy;
        private Instant assignedAt;
        private boolean removable;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubDepartmentGroup {
        private String subDeptCode;
        private String subDeptName;
        private int userCount;
        private int deskCount;
    }
}
