package team.sangbu3jo.apimodule.auth.security;

public class SecurityConstants {
    // 누구나 접근할 수 있는 URI 목록을 배열로 관리합니다.
    public static final String[] AUTH_WHITELIST = {
            "/api/v1/auth/**",
            "/api/swagger-ui/**",
            "/api/v3/api-docs/**",
            "/api/v1/consultations",
            "/api/v1/consultations/faq-sessions",
            "/api/v1/consultations/*/messages",
            // 나중에 추가할 공개 API가 있다면 여기에만 한 줄 추가하면 됩니다!
            // "/api/v1/public/**"
            //"/api/v1/consultations/waiting/**",
            "/api/health",
            // K8s liveness/readiness probes (no auth)
            "/actuator/**",
            "/actuator/health",
            "/api/actuator/**",
            "/api/actuator/health"
    };
}