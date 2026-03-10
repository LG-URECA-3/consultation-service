package team.sangbu3jo.apimodule.auth.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import team.sangbu3jo.apimodule.auth.controller.docs.AuthApiDocs;
import team.sangbu3jo.apimodule.auth.dto.AuthTokenResponse;
import team.sangbu3jo.apimodule.auth.dto.GoogleLoginRequest;
import team.sangbu3jo.apimodule.auth.dto.RefreshTokenRequest;
import team.sangbu3jo.apimodule.auth.service.AuthService;
import team.sangbu3jo.apimodule.support.api.ApiResponse;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController implements AuthApiDocs {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Override
    @PostMapping("/google")
    public ApiResponse<AuthTokenResponse> loginWithGoogle(
            @Valid @RequestBody GoogleLoginRequest request
    ) {
        return ApiResponse.ok(authService.loginWithGoogle(request.idToken()));
    }

    @Override
    @PostMapping("/refresh")
    public ApiResponse<AuthTokenResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        return ApiResponse.ok(authService.refresh(request.refreshToken()));
    }
}