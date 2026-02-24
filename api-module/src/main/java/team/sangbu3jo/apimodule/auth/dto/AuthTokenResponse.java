package team.sangbu3jo.apimodule.auth.dto;

public record AuthTokenResponse(
        String accessToken,
        String refreshToken,
        UserSummary user
) {
    public record UserSummary(
            Long id,
            String name,
            String email,
            String role
    ) {}
}