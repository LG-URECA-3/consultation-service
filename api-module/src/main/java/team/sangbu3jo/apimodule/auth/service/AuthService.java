package team.sangbu3jo.apimodule.auth.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.jsonwebtoken.Claims;
import team.sangbu3jo.apimodule.auth.dto.AuthTokenResponse;
import team.sangbu3jo.apimodule.auth.google.GoogleTokenVerifier;
import team.sangbu3jo.apimodule.auth.jwt.JwtProvider;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.domain.User;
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

    @Transactional(readOnly = true)
    public AuthTokenResponse loginWithGoogle(String idToken) {
        var googleUser = googleTokenVerifier.verify(idToken);

        User user = userRepository.findByEmailAndIsActiveTrue(googleUser.email())
                .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_REGISTERED));

        String role = extractRole(user);
        String accessToken = jwtProvider.generateAccessToken(user.getUserId(), user.getEmail(), role);
        String refreshToken = jwtProvider.generateRefreshToken(user.getUserId());

        return AuthTokenResponse.of(
                accessToken,
                refreshToken,
                3600L, // 추후 provider에서 getter 제공하면 더 좋음
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                role
        );
    }

    @Transactional(readOnly = true)
    public AuthTokenResponse refresh(String refreshToken) {
        Claims claims = jwtProvider.parseRefreshClaims(refreshToken);

        Long userId = Long.valueOf(claims.getSubject());

        // PK/메서드명 실제 구조 맞는지 확인!
        User user = userRepository.findById(userId)
                .filter(this::isActiveUser)
                .orElseThrow(() -> new ApiException(ErrorCode.AUTH_INVALID_REFRESH_TOKEN));

        String role = extractRole(user);
        String newAccessToken = jwtProvider.generateAccessToken(user.getUserId(), user.getEmail(), role);
        String newRefreshToken = jwtProvider.generateRefreshToken(user.getUserId());

        return AuthTokenResponse.of(
                newAccessToken,
                newRefreshToken,
                3600L,
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                role
        );
    }

    private boolean isActiveUser(User user) {
        return Boolean.TRUE.equals(user.getIsActive());
    }

    private String extractRole(User user) {
        return String.valueOf(user.getRoleCode());
    }
}