package com.cloudpos.framework.security;

import com.cloudpos.common.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Convenience helpers for reading the authenticated user from the security context.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * Returns the current authenticated {@link LoginUser}.
     *
     * @return authenticated login user
     * @throws UnauthorizedException when the request does not carry a valid login user
     */
    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser)) {
            throw new UnauthorizedException("login required");
        }
        return (LoginUser) authentication.getPrincipal();
    }
}
