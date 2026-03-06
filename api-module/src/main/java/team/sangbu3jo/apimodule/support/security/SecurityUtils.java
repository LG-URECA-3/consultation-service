package team.sangbu3jo.apimodule.support.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import team.sangbu3jo.apimodule.auth.security.AuthUser;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null || !auth.isAuthenticated()) {
            throw new ApiException(ErrorCode.AUTH_UNAUTHORIZED); // 너희 에러코드에 맞게
        }

        Object principal = auth.getPrincipal();

        // ✅ 여기 추가 (핵심)
        if (principal instanceof AuthUser au) {
            return au.getUserId(); // AuthUser가 record면 userId(), class면 getUserId()
        }

        if (principal instanceof Long l) return l;

        if (principal instanceof String s) {
            try { return Long.parseLong(s); } catch (NumberFormatException ignored) {}
        }

        throw new ApiException(ErrorCode.AUTH_UNAUTHORIZED);
    }
}