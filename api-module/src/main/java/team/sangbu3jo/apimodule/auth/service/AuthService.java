package team.sangbu3jo.apimodule.auth.service;

import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;
import team.sangbu3jo.apimodule.auth.dto.AuthTokenResponse;
import team.sangbu3jo.apimodule.auth.google.GoogleTokenVerifier;
import team.sangbu3jo.apimodule.auth.jwt.JwtProvider;
import team.sangbu3jo.coremodule.consultation.domain.User;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;

// TODO: 실제 User 엔티티 경로로 변경
import team.sangbu3jo.coremodule.consultation.repository.UserRepository;

@Service
public class AuthService {

    private final GoogleTokenVerifier googleTokenVerifier;
    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;

    public AuthService(
            GoogleTokenVerifier googleTokenVerifier,
            UserRepository userRepository,
            JwtProvider jwtProvider
    ) {
        this.googleTokenVerifier = googleTokenVerifier;
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
    }

    public AuthTokenResponse loginWithGoogle(String idToken) {
        var googleUser = googleTokenVerifier.verify(idToken);

        User user = userRepository.findByEmailAndIsActiveTrue(googleUser.email())
                .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_REGISTERED));

        String role = extractRole(user); // 엔티티 구조에 맞게 수정
        String accessToken = jwtProvider.generateAccessToken(user.getUserId(), user.getEmail(), role);
        String refreshToken = jwtProvider.generateRefreshToken(user.getUserId());

        return new AuthTokenResponse(
                accessToken,
                refreshToken,
                new AuthTokenResponse.UserSummary(
                        user.getUserId(),
                        user.getName(),   // 필드명 다르면 수정
                        user.getEmail(),
                        role
                )
        );
    }

    public AuthTokenResponse refresh(String refreshToken) {
        Claims claims = jwtProvider.parseRefreshClaims(refreshToken);

        Long userId = Long.valueOf(claims.getSubject());

        User user = userRepository.findById(userId)
                .filter(this::isActiveUser)
                .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_REGISTERED));

        String role = extractRole(user);
        String newAccessToken = jwtProvider.generateAccessToken(user.getUserId(), user.getEmail(), role);

        // refresh 토큰 회전(rotate) 전략: 새 refresh 발급
        String newRefreshToken = jwtProvider.generateRefreshToken(user.getUserId());

        return new AuthTokenResponse(
                newAccessToken,
                newRefreshToken,
                new AuthTokenResponse.UserSummary(
                        user.getUserId(),
                        user.getName(),
                        user.getEmail(),
                        role
                )
        );
    }

    private boolean isActiveUser(User user) {
        // TODO: 실제 엔티티 필드명에 맞춰 수정
        return Boolean.TRUE.equals(user.getIsActive());
    }

    private String extractRole(User user) {
        // TODO: 엔티티 구조에 따라 수정
        // 예1) user.getRole()가 String
        // return user.getRole();

        // 예2) user.getRoleCode()가 enum/string
        return String.valueOf(user.getRoleCode());
    }
}