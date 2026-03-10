package team.sangbu3jo.apimodule.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import team.sangbu3jo.apimodule.auth.security.AuthUser;
import team.sangbu3jo.apimodule.support.api.ApiResponse;

import java.util.Map;

@RestController
public class AuthTestController {

    @Operation(summary = "내 정보 조회", description = "Access Token 필요")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "data": {
                                        "userId": 1,
                                        "email": "aazzaazzaaqq1@gmail.com",
                                        "role": "AGENT"
                                      },
                                      "error": null
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": false,
                                      "data": null,
                                      "error": {
                                        "code": "AUTH_401",
                                        "message": "인증이 필요합니다.",
                                        "details": {}
                                      }
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "권한 없음",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": false,
                                      "data": null,
                                      "error": {
                                        "code": "AUTH_403",
                                        "message": "접근 권한이 없습니다.",
                                        "details": {}
                                      }
                                    }
                                    """)
                    )
            )
    })

    @GetMapping("/api/v1/users/me")
    public ApiResponse<Map<String, Object>> me(@AuthenticationPrincipal AuthUser authUser) {
        return ApiResponse.ok(Map.of(
                "userId", authUser.getUserId(),
                "email", authUser.getEmail(),
                "role", authUser.getRole()
        ));
    }
}