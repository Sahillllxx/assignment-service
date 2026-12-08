package com.indigo.util;

import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.Objects;

@Component
public class ApiUtils {

    public static String resolveActorId(String headerUserId, Principal principal) {
        if (headerUserId != null && !headerUserId.trim().isEmpty()) {
            return headerUserId.trim();
        }
        if (Objects.nonNull(principal) && Objects.nonNull(principal.getName()) && !principal.getName().isEmpty()) {
            return principal.getName();
        }
        return "system";
    }
}
