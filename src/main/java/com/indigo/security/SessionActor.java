package com.indigo.security;

import com.indigo.model.AssignmentTarget;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionActor {
    private String userId;
    private String mail;
    private String userType;
    private String activeDeskId;
    /** Resolved assignee id used in FlightAssignment lists (email for USER, deskId for DESK). */
    private String assigneeId;
    private String assigneeType;
    /** Session used to authenticate this actor, forwarded on downstream user-service calls. */
    private String sessionId;

    public AssignmentTarget toTarget() {
        return AssignmentTarget.builder()
                .assigneeId(assigneeId)
                .assigneeType(assigneeType)
                .build();
    }
}
