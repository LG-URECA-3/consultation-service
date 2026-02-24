package team.sangbu3jo.apimodule.auth.service;

import org.springframework.stereotype.Service;
import team.sangbu3jo.apimodule.auth.dto.AuthTokenResponse;
import team.sangbu3jo.apimodule.auth.google.GoogleTokenVerifier;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;

@Service
public class AuthService {

    private final GoogleTokenVerifier googleTokenVerifier;

    public AuthService(GoogleTokenVerifier googleTokenVerifier) {
        this.googleTokenVerifier = googleTokenVerifier;
    }

    public AuthTokenResponse loginWithGoogle(String idToken) {
        var googleUser = googleTokenVerifier.verify(idToken);

        // TODO: users 테이블(email 기준) 조회
        // 없으면:
        // throw new ApiException(ErrorCode.AUTH_USER_NOT_REGISTERED);

        // TODO: JWT 발급 전까지 임시 응답
        return new AuthTokenResponse(
                "temp-access-token",
                "temp-refresh-token",
                new AuthTokenResponse.UserSummary(
                        1L,
                        googleUser.name() != null ? googleUser.name() : "사용자",
                        googleUser.email(),
                        "AGENT"
                )
        );
    }
}