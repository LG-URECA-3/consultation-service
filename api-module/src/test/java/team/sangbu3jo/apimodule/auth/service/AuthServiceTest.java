package team.sangbu3jo.apimodule.auth.service;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import team.sangbu3jo.apimodule.auth.dto.AuthTokenResponse;
import team.sangbu3jo.apimodule.auth.google.GoogleTokenVerifier;
import team.sangbu3jo.apimodule.auth.jwt.JwtProvider;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.domain.User;
import team.sangbu3jo.coremodule.consultation.domain.UserRole;
import team.sangbu3jo.coremodule.consultation.repository.UserRepository;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private GoogleTokenVerifier googleTokenVerifier;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtProvider jwtProvider;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("구글 로그인 성공: 등록된 사용자면 Access/Refresh 토큰 발급")
    void loginWithGoogle_success() {
        // given
        String idToken = "google-id-token";
        var googlePayload = new GoogleTokenVerifier.GoogleUserPayload(
                "google-sub-123",
                "user@gmail.com",
                "홍길동"
        );

        User user = User.builder()
                .userId(1L)
                .email("user@gmail.com")
                .name("홍길동")
                .roleCode(UserRole.AGENT)
                .isActive(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        given(googleTokenVerifier.verify(idToken)).willReturn(googlePayload);
        given(userRepository.findByEmailAndIsActiveTrue("user@gmail.com")).willReturn(Optional.of(user));
        given(jwtProvider.generateAccessToken(1L, "user@gmail.com", "AGENT")).willReturn("access-token");
        given(jwtProvider.generateRefreshToken(1L)).willReturn("refresh-token");

        // when
        AuthTokenResponse response = authService.loginWithGoogle(idToken);

        // then
        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        assertThat(response.user().userId()).isEqualTo(1L);
        assertThat(response.user().email()).isEqualTo("user@gmail.com");
        assertThat(response.user().role()).isEqualTo("AGENT");
    }

    @Test
    @DisplayName("구글 로그인 실패: 등록되지 않은 사용자면 AUTH_USER_NOT_REGISTERED")
    void loginWithGoogle_fail_userNotRegistered() {
        // given
        String idToken = "google-id-token";
        var googlePayload = new GoogleTokenVerifier.GoogleUserPayload(
                "google-sub-123",
                "nouser@gmail.com",
                "없는유저"
        );

        given(googleTokenVerifier.verify(idToken)).willReturn(googlePayload);
        given(userRepository.findByEmailAndIsActiveTrue("nouser@gmail.com")).willReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> authService.loginWithGoogle(idToken))
                .isInstanceOf(ApiException.class)
                .satisfies(e -> {
                    ApiException ex = (ApiException) e;
                    assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.AUTH_USER_NOT_REGISTERED);
                });
    }

    @Test
    @DisplayName("Refresh 성공: refresh token으로 새 토큰 발급")
    void refresh_success() {
        // given
        Claims claims = mock(Claims.class);
        given(claims.getSubject()).willReturn("1");

        User user = User.builder()
                .userId(1L)
                .email("user@gmail.com")
                .name("홍길동")
                .roleCode(UserRole.AGENT)
                .isActive(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        given(jwtProvider.parseRefreshClaims("refresh-token")).willReturn(claims);
        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(jwtProvider.generateAccessToken(1L, "user@gmail.com", "AGENT")).willReturn("new-access-token");
        given(jwtProvider.generateRefreshToken(1L)).willReturn("new-refresh-token");

        // when
        AuthTokenResponse response = authService.refresh("refresh-token");

        // then
        assertThat(response.accessToken()).isEqualTo("new-access-token");
        assertThat(response.refreshToken()).isEqualTo("new-refresh-token");
    }

    @Test
    @DisplayName("Refresh 실패: 비활성 사용자면 AUTH_INVALID_REFRESH_TOKEN")
    void refresh_fail_inactiveUser() {
        // given
        Claims claims = mock(Claims.class);
        given(claims.getSubject()).willReturn("1");

        User inactiveUser = User.builder()
                .userId(1L)
                .email("user@gmail.com")
                .name("홍길동")
                .roleCode(UserRole.AGENT)
                .isActive(false)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        given(jwtProvider.parseRefreshClaims("refresh-token")).willReturn(claims);
        given(userRepository.findById(1L)).willReturn(Optional.of(inactiveUser));

        // when / then
        assertThatThrownBy(() -> authService.refresh("refresh-token"))
                .isInstanceOf(ApiException.class)
                .satisfies(e -> {
                    ApiException ex = (ApiException) e;
                    assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);
                });
    }
}