package com.indigo.client;

import com.indigo.dto.CommonResponse;
import com.indigo.exception.UnauthorizedSessionException;
import com.indigo.model.userservice.DeskLookupSummary;
import com.indigo.model.userservice.UserLookupSummary;
import com.indigo.security.UserContextResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceClient {

    public static final String COOKIE_SESSION = "APP_SESSION";

    private final UserServiceFeignClient feignClient;

    public UserContextResponse.UserData fetchCurrentUser(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            throw new UnauthorizedSessionException("Missing APP_SESSION cookie");
        }
        try {
            UserContextResponse response = feignClient.fetchCurrentUser(cookieHeader(sessionId));
            if (response == null || !response.isSuccess() || response.getData() == null) {
                String reason = response != null && StringUtils.hasText(response.getError())
                        ? response.getError()
                        : "Invalid or expired user session";
                throw new UnauthorizedSessionException(reason);
            }
            return response.getData();
        } catch (FeignException exception) {
            int status = exception.status();
            if (status == 401 || status == 403) {
                throw new UnauthorizedSessionException("Invalid or expired session");
            }
            log.error("User-service /auth/me failed: status={}, body={}", status, exception.contentUTF8());
            throw new UnauthorizedSessionException("Unable to authenticate session with user-service");
        }
    }

    public List<UserLookupSummary> lookupUsers(List<String> mails, String sessionId) {
        if (mails == null || mails.isEmpty()) {
            return List.of();
        }
        try {
            CommonResponse<List<UserLookupSummary>> response = feignClient.lookupUsers(
                    cookieHeader(sessionId),
                    Map.of("mails", mails));
            return response != null && response.getData() != null ? response.getData() : List.of();
        } catch (FeignException exception) {
            log.error("User lookup failed for {} mails: status={}, message={}",
                    mails.size(), exception.status(), exception.getMessage());
            return List.of();
        }
    }

    public List<DeskLookupSummary> lookupDesks(List<String> deskIds, String sessionId) {
        if (deskIds == null || deskIds.isEmpty()) {
            return List.of();
        }
        try {
            CommonResponse<List<DeskLookupSummary>> response = feignClient.lookupDesks(
                    cookieHeader(sessionId),
                    Map.of("deskIds", deskIds));
            return response != null && response.getData() != null ? response.getData() : List.of();
        } catch (FeignException exception) {
            log.error("Desk lookup failed for {} deskIds: status={}, message={}",
                    deskIds.size(), exception.status(), exception.getMessage());
            return List.of();
        }
    }

    private String cookieHeader(String sessionId) {
        return COOKIE_SESSION + "=" + sessionId;
    }
}
