package com.indigo.adapters.context;

import com.indigo.compute.extract.model.DeskAssignmentConfig;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DeskConfigDeleteContext {
    private String deskId;
    private String actorId;
    private DeskAssignmentConfig existingConfig;
    private DeskAssignmentConfig savedConfig;
    private String validationError;
}
