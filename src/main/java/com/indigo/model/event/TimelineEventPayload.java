package com.indigo.model.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TimelineEventPayload {
    private String id;
    private Current current;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Current {
        private Aircraft aircraft;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Aircraft {
        private String type;
    }
}
