package com.indigo.security;

import com.indigo.client.UserServiceClient;
import com.indigo.exception.UnauthorizedSessionException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class SessionActorResolver {

    private final UserServiceClient userServiceClient;

    public SessionActor resolve(HttpServletRequest request) {
        String sessionId = extractSessionCookie(request);
        if (!StringUtils.hasText(sessionId)) {
            throw new UnauthorizedSessionException("Missing APP_SESSION cookie");
        }
        UserContextResponse.UserData userData = userServiceClient.fetchCurrentUser(sessionId);
        String activeDeskId = trimToNull(userData.getActiveDeskId());
        String mail = trimToNull(userData.getMail());

        String assigneeType;
        String assigneeId;
        if (activeDeskId != null) {
            assigneeType = "DESK";
            assigneeId = activeDeskId;
        } else {
            if (mail == null) {
                throw new UnauthorizedSessionException("Authenticated user email is missing");
            }
            assigneeType = "USER";
            assigneeId = mail.toLowerCase(Locale.ROOT);
        }

        return SessionActor.builder()
                .userId(trimToNull(userData.getUserId()))
                .mail(mail != null ? mail.toLowerCase(Locale.ROOT) : null)
                .userType(trimToNull(userData.getUserType()))
                .activeDeskId(activeDeskId)
                .assigneeId(assigneeId)
                .assigneeType(assigneeType)
                .sessionId(sessionId)
                .build();
    }

    private String extractSessionCookie(HttpServletRequest request) {
        if (request == null || request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (UserServiceClient.COOKIE_SESSION.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) {
                return cookie.getValue().trim();
            }
        }
        return null;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
