package team.sangbu3jo.apimodule.auth.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import team.sangbu3jo.apimodule.auth.jwt.JwtProvider;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static team.sangbu3jo.apimodule.auth.security.SecurityConstants.AUTH_WHITELIST;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private static final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthenticationFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();

        log.info("Checking filter for URI: {}", uri); // 임시 로그
        
        // AUTH_WHITELIST 배열을 순회하면서, 현재 요청 URI가 패턴에 맞는지 검사합니다.
        // 하나라도 일치하면 true를 반환하여 필터를 건너뜁니다.
        return Arrays.stream(AUTH_WHITELIST)
                .anyMatch(pattern -> pathMatcher.match(pattern, uri));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String bearer = request.getHeader("Authorization");

        if (bearer == null || !bearer.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = bearer.substring(7);

        Claims claims = jwtProvider.parseClaims(token);
        String type = claims.get("type", String.class);
        if (!"access".equals(type)) {
            log.warn("Token type is not access. type={}", type);
            filterChain.doFilter(request, response);
            return;
        }

        Long userId = Long.valueOf(claims.getSubject());
        String email = claims.get("email", String.class);
        String role = claims.get("role", String.class);

        log.info("JWT subject={}, type={}, email={}, role={}",
                claims.getSubject(),
                claims.get("type", String.class),
                claims.get("email", String.class),
                claims.get("role", String.class));

        AuthUser authUser = new AuthUser(userId, email, role);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        authUser,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}