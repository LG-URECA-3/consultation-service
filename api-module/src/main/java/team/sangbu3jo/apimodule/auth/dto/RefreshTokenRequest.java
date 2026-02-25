package team.sangbu3jo.apimodule.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "토큰 재발급 요청")
public record RefreshTokenRequest(

        @Schema(
                description = "사내 Refresh Token",
                example = "eyJhbGciOiJIUzI1NiJ9..."
        )
        @NotBlank
        String refreshToken
) {}