package com.indigo.client;

import com.indigo.dto.CommonResponse;
import com.indigo.model.userservice.DeskLookupSummary;
import com.indigo.model.userservice.UserLookupSummary;
import com.indigo.security.UserContextResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Map;

@FeignClient(name = "userService", url = "${app.user-service-url}")
public interface UserServiceFeignClient {

    @GetMapping("/auth/me")
    UserContextResponse fetchCurrentUser(@RequestHeader("Cookie") String cookie);

    @PostMapping("/api/v1/users/lookup")
    CommonResponse<List<UserLookupSummary>> lookupUsers(@RequestHeader("Cookie") String cookie,
                                                        @RequestBody Map<String, List<String>> request);

    @PostMapping("/api/v1/desks/lookup")
    CommonResponse<List<DeskLookupSummary>> lookupDesks(@RequestHeader("Cookie") String cookie,
                                                        @RequestBody Map<String, List<String>> request);
}
