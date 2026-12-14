package com.indigo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentTarget {
    private String assigneeId;
    private String assigneeType;

    public AssignmentTargetType targetType() {
        return AssignmentTargetType.fromNullable(assigneeType);
    }
}
