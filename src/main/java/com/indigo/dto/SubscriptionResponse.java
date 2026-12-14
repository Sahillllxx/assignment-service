package com.indigo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {
    private String flightId;
    private String assigneeId;
    private String assigneeType;
    private String source;
    private boolean subscribed;
    private boolean canUnsubscribe;
}
