package team.sangbu3jo.apimodule.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "로그인/재발급 응답")
public record AuthTokenResponse(

        @Schema(description = "Access Token")
        String accessToken,

        @Schema(description = "Refresh Token")
        String refreshToken,

        @Schema(description = "Access Token 만료까지 남은 초", example = "3600")
        Long expiresIn,

        @Schema(description = "로그인 사용자 정보")
        UserSummary user
) {
    public static AuthTokenResponse of(
            String accessToken,
            String refreshToken,
            Long expiresIn,
            Long userId,
            String name,
            String email,
            String role
    ) {
        return new AuthTokenResponse(
                accessToken,
                refreshToken,
                expiresIn,
                new UserSummary(userId, name, email, role)
        );
    }

    @Schema(description = "사용자 요약 정보")
    public record UserSummary(
            @Schema(description = "사용자 ID", example = "1")
            Long userId,

            @Schema(description = "이름", example = "홍길동")
            String name,

            @Schema(description = "이메일", example = "test@gmail.com")
            String email,

            @Schema(description = "권한", example = "AGENT")
            String role
    ) {}
}