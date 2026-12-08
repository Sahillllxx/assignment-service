package com.indigo.adapters.context;

import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.compute.index.model.AssignmentIndexSnapshot;
import com.indigo.dto.DeskConfigPayload;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
public class DeskConfigSaveContext {
    private final DeskConfigPayload request;
    private final String actorId;
    private DeskAssignmentConfig existingConfig;
    private DeskAssignmentConfig preparedConfig;
    private DeskAssignmentConfig savedConfig;
    private AssignmentIndexSnapshot indexSnapshot;
    private String validationError;
}
