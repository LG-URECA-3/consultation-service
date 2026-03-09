package team.sangbu3jo.apimodule.auth.jwt;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;

@Component
public class JwtProvider {

    @Value("${app.auth.jwt.secret}")
    private String secret;

    @Value("${app.auth.jwt.access-token-exp-minutes}")
    private long accessTokenExpMinutes;

    @Value("${app.auth.jwt.refresh-token-exp-days}")
    private long refreshTokenExpDays;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 characters.");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(Long userId, String email, String role) {
        Instant now = Instant.now();
        Instant exp = now.plus(accessTokenExpMinutes, ChronoUnit.MINUTES);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claims(Map.of(
                        "email", email,
                        "role", role,
                        "type", "access"
                ))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(secretKey)
                .compact();
    }

    public String generateRefreshToken(Long userId) {
        Instant now = Instant.now();
        Instant exp = now.plus(refreshTokenExpDays, ChronoUnit.DAYS);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claims(Map.of("type", "refresh"))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(secretKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            String type = getTokenTypeSafely(e);
            if ("refresh".equals(type)) {
                throw new ApiException(ErrorCode.AUTH_EXPIRED_REFRESH_TOKEN);
            }
            throw new ApiException(ErrorCode.AUTH_EXPIRED_ACCESS_TOKEN);
        } catch (JwtException | IllegalArgumentException e) {
            throw new ApiException(ErrorCode.AUTH_INVALID_ACCESS_TOKEN);
        }
    }

    public Claims parseRefreshClaims(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            validateRefreshTokenType(claims);
            return claims;

        } catch (ExpiredJwtException e) {
            throw new ApiException(ErrorCode.AUTH_EXPIRED_REFRESH_TOKEN);
        } catch (JwtException | IllegalArgumentException e) {
            throw new ApiException(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);
        }
    }

    public void validateAccessToken(String token) {
        Claims claims = parseClaims(token);
        String type = claims.get("type", String.class);
        if (!"access".equals(type)) {
            throw new ApiException(ErrorCode.AUTH_INVALID_ACCESS_TOKEN);
        }
    }

    private void validateRefreshTokenType(Claims claims) {
        String type = claims.get("type", String.class);
        if (!"refresh".equals(type)) {
            throw new ApiException(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);
        }
    }

    private String getTokenTypeSafely(ExpiredJwtException e) {
        try {
            return e.getClaims().get("type", String.class);
        } catch (Exception ignored) {
            return null;
        }
    }
}