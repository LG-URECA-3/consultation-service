package team.sangbu3jo.apimodule.auth.google;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.Map;

@Component
public class GoogleTokenVerifier {

    private final GoogleIdTokenVerifier verifier;

    public GoogleTokenVerifier(@Value("${app.auth.google-client-id}") String googleClientId) {
        this.verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance()
        )
                // [검증 포인트 1] audience(aud) 검증
                // 토큰의 aud 값이 "우리 구글 클라이언트 ID"와 일치해야 통과
                .setAudience(Collections.singletonList(googleClientId))
                .build();
    }

    public GoogleUserPayload verify(String idTokenString) {
        try {
            // [검증 포인트 0] 형식 1차 검증 (JWT 형태인지)
            // JWT는 "header.payload.signature" 형태라 '.'이 2개여야 함
            if (idTokenString == null || idTokenString.isBlank() || idTokenString.chars().filter(ch -> ch == '.').count() != 2) {
                System.out.println("형태 불일치");
                throw new ApiException(ErrorCode.AUTH_INVALID_GOOGLE_TOKEN);
            }

            // [검증 포인트 2] 구글 서명 + 만료(exp) + audience(aud) 등 핵심 검증
            // 내부적으로 구글 공개키로 서명 검증함
            GoogleIdToken idToken = verifier.verify(idTokenString);

            // verify 결과가 null이면 서명/만료/audience 등 검증 실패
            if (idToken == null) {
                System.out.println("verify == null");
                throw new ApiException(ErrorCode.AUTH_INVALID_GOOGLE_TOKEN);
            }

            GoogleIdToken.Payload payload = idToken.getPayload();

            // [검증 포인트 3] issuer(iss) 검증
            // 토큰 발급자가 실제 구글 계정 서버인지 확인
            String issuer = payload.getIssuer();
            if (!"accounts.google.com".equals(issuer) && !"https://accounts.google.com".equals(issuer)) {
                System.out.println("실제 구글 계정 서버 X");
                throw new ApiException(ErrorCode.AUTH_INVALID_GOOGLE_TOKEN);
            }

            // payload에서 필요한 값 추출
            String email = payload.getEmail();
            System.out.println("google email = [" + email + "]");
            Boolean emailVerified = (Boolean) payload.getEmailVerified();
            String sub = payload.getSubject();   // 구글 계정 고유 식별자
            String name = (String) payload.get("name");

            // [검증 포인트 4] 필수 값 존재 여부 검증
            if (email == null || sub == null) {
                System.out.println("이메일 존재 X");
                throw new ApiException(ErrorCode.AUTH_INVALID_GOOGLE_TOKEN);
            }

            // [검증 포인트 5] 구글 이메일 인증 여부 검증
            if (emailVerified == null || !emailVerified) {
                System.out.println("구글 이메일 인증 X");
                throw new ApiException(ErrorCode.AUTH_GOOGLE_EMAIL_NOT_VERIFIED);
            }

            return new GoogleUserPayload(sub, email, name);

        } catch (IllegalArgumentException | GeneralSecurityException | IOException e) {
            // 토큰 파싱 오류 / 서명 검증 오류 / 네트워크 오류 등을
            // 우리 서비스 공통 에러 형식으로 변환
            throw new ApiException(
                    ErrorCode.AUTH_INVALID_GOOGLE_TOKEN,
                    Map.of("reason", e.getMessage() == null ? "token verify error" : e.getMessage())
            );
        }
    }

    public record GoogleUserPayload(
            String googleSub,
            String email,
            String name
    ) {}
}