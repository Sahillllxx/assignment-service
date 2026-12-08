package com.indigo.dto;

import lombok.Data;

@Data
public class DeskConfigSaveRequest {
    private final DeskConfigPayload config;
    private final String actorId;
}
