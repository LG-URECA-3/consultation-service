package team.sangbu3jo.apimodule.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import team.sangbu3jo.apimodule.auth.dto.AuthTokenResponse;
import team.sangbu3jo.apimodule.auth.dto.GoogleLoginRequest;
import team.sangbu3jo.apimodule.auth.dto.RefreshTokenRequest;
import team.sangbu3jo.apimodule.auth.service.AuthService;
import team.sangbu3jo.apimodule.support.api.ApiResponse;

@Tag(name = "Auth", description = "인증/인가 API")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(
            summary = "구글 로그인",
            description = "프론트에서 받은 Google ID Token을 검증한 뒤, 사내 Access/Refresh JWT를 발급합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "로그인 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "성공 응답",
                                    value = """
                                    {
                                      "success": true,
                                      "data": {
                                        "accessToken": "eyJhbGciOiJIUzI1NiJ9.access-token-sample",
                                        "refreshToken": "eyJhbGciOiJIUzI1NiJ9.refresh-token-sample",
                                        "expiresIn": 3600,
                                        "user": {
                                          "userId": 1,
                                          "name": "홍길동",
                                          "email": "aazzaazzaaqq1@gmail.com",
                                          "role": "AGENT"
                                        }
                                      },
                                      "error": null
                                    }
                                    """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "유효하지 않은 Google 토큰",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "유효하지 않은 구글 토큰",
                                    value = """
                                    {
                                      "success": false,
                                      "data": null,
                                      "error": {
                                        "code": "AUTH_001",
                                        "message": "유효하지 않은 Google ID Token입니다.",
                                        "details": {
                                          "reason": "token verify error"
                                        }
                                      }
                                    }
                                    """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "미등록 사용자",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "미등록 사용자",
                                    value = """
                                    {
                                      "success": false,
                                      "data": null,
                                      "error": {
                                        "code": "AUTH_003",
                                        "message": "등록되지 않은 사용자입니다.",
                                        "details": {}
                                      }
                                    }
                                    """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "요청 값 검증 실패",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "idToken 누락",
                                    value = """
                                    {
                                      "success": false,
                                      "data": null,
                                      "error": {
                                        "code": "COMMON_400",
                                        "message": "요청 값이 올바르지 않습니다.",
                                        "details": {
                                          "idToken": "공백일 수 없습니다"
                                        }
                                      }
                                    }
                                    """
                            )
                    )
            )
    })
    @PostMapping("/google")
    public ApiResponse<AuthTokenResponse> loginWithGoogle(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Google 로그인 성공 후 프론트에서 받은 ID Token(response.credential)",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "구글 로그인 요청",
                                    value = """
                                    {
                                      "idToken": "eyJhbGciOiJSUzI1NiIsImtpZCI6..."
                                    }
                                    """
                            )
                    )
            )
            @Valid @RequestBody GoogleLoginRequest request
    ) {
        return ApiResponse.ok(authService.loginWithGoogle(request.idToken()));
    }

    @Operation(
            summary = "토큰 재발급",
            description = "Refresh Token으로 새로운 Access/Refresh 토큰을 재발급합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "재발급 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "재발급 성공",
                                    value = """
                                    {
                                      "success": true,
                                      "data": {
                                        "accessToken": "eyJhbGciOiJIUzI1NiJ9.new-access-token",
                                        "refreshToken": "eyJhbGciOiJIUzI1NiJ9.new-refresh-token",
                                        "expiresIn": 3600,
                                        "user": {
                                          "userId": 1,
                                          "name": "홍길동",
                                          "email": "aazzaazzaaqq1@gmail.com",
                                          "role": "AGENT"
                                        }
                                      },
                                      "error": null
                                    }
                                    """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "유효하지 않거나 만료된 Refresh Token",
                    content = @Content(
                            mediaType = "application/json",
                            examples = {
                                    @ExampleObject(
                                            name = "만료된 리프레시 토큰",
                                            value = """
                                            {
                                              "success": false,
                                              "data": null,
                                              "error": {
                                                "code": "AUTH_005",
                                                "message": "만료된 Refresh Token입니다.",
                                                "details": {}
                                              }
                                            }
                                            """
                                    ),
                                    @ExampleObject(
                                            name = "유효하지 않은 리프레시 토큰",
                                            value = """
                                            {
                                              "success": false,
                                              "data": null,
                                              "error": {
                                                "code": "AUTH_006",
                                                "message": "유효하지 않은 Refresh Token입니다.",
                                                "details": {}
                                              }
                                            }
                                            """
                                    )
                            }
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "요청 값 검증 실패",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "refreshToken 누락",
                                    value = """
                                    {
                                      "success": false,
                                      "data": null,
                                      "error": {
                                        "code": "COMMON_400",
                                        "message": "요청 값이 올바르지 않습니다.",
                                        "details": {
                                          "refreshToken": "공백일 수 없습니다"
                                        }
                                      }
                                    }
                                    """
                            )
                    )
            )
    })
    @PostMapping("/refresh")
    public ApiResponse<AuthTokenResponse> refresh(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "로그인 응답에서 받은 Refresh Token",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "토큰 재발급 요청",
                                    value = """
                                    {
                                      "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
                                    }
                                    """
                            )
                    )
            )
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        return ApiResponse.ok(authService.refresh(request.refreshToken()));
    }
}