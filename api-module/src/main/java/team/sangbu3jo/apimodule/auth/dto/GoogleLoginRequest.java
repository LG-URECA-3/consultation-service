package team.sangbu3jo.apimodule.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "구글 로그인 요청")
public record GoogleLoginRequest(

        @Schema(
                description = "Google ID Token (JWT 형식, 점 2개 포함)",
                example = "eyJhbGciOiJSUzI1NiIsImtpZCI6..."
        )
        @NotBlank
        String idToken
) {}