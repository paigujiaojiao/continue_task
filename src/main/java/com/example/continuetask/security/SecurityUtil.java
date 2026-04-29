package com.example.continuetask.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtil {
    public TokenPrincipal currentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof TokenPrincipal principal)) {
            throw new IllegalStateException("No authenticated principal");
        }
        return principal;
    }

    public Long currentUserId() {
        return currentPrincipal().getUserId();
    }

    /** 未携带 JWT 或未登录时返回 null，供允许匿名访问的接口使用 */
    public Long currentUserIdOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof TokenPrincipal principal)) {
            return null;
        }
        return principal.getUserId();
    }

    public String currentRole() {
        return currentPrincipal().getRole();
    }
}

