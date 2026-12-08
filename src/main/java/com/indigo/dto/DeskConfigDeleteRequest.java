package com.indigo.dto;

import lombok.Data;

@Data
public class DeskConfigDeleteRequest {
    private final String deskId;
    private final String actorId;
}
