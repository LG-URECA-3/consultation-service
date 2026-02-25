package team.sangbu3jo.apimodule.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthTokenResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Long accessTokenExpiresInSeconds;
    private UserSummary user;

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
                "Bearer",
                expiresIn,
                new UserSummary(userId, name, email, role)
        );
    }

    @Getter
    @AllArgsConstructor
    public static class UserSummary {
        private Long userId;
        private String name;
        private String email;
        private String role;
    }
}