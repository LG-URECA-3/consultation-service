package team.sangbu3jo.apimodule.auth.service;

import org.springframework.stereotype.Service;
import team.sangbu3jo.apimodule.auth.dto.AuthTokenResponse;

@Service
public class AuthService {

    public AuthTokenResponse loginWithGoogle(String idToken) {
        // TODO: Google ID Token 검증
        // TODO: 사내 사용자 조회
        // TODO: JWT 발급

        // 임시 응답 (컨트롤러 연결 테스트용)
        return new AuthTokenResponse(
                "temp-access-token",
                "temp-refresh-token",
                new AuthTokenResponse.UserSummary(
                        1L,
                        "테스트사용자",
                        "test@example.com",
                        "AGENT"
                )
        );
    }
}