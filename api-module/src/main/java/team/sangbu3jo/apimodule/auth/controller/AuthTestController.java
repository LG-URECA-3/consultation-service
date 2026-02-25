package team.sangbu3jo.apimodule.auth.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import team.sangbu3jo.apimodule.auth.security.AuthUser;
import team.sangbu3jo.apimodule.support.api.ApiResponse;

import java.util.Map;

@RestController
public class AuthTestController {

    @GetMapping("/api/v1/users/me")
    public ApiResponse<Map<String, Object>> me(@AuthenticationPrincipal AuthUser authUser) {
        return ApiResponse.ok(Map.of(
                "userId", authUser.getUserId(),
                "email", authUser.getEmail(),
                "role", authUser.getRole()
        ));
    }
}