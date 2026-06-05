package com.cloudpos.framework.security;

import com.cloudpos.common.constant.HeaderConstants;
import com.cloudpos.common.enums.ResultCode;
import com.cloudpos.common.exception.ForbiddenException;
import com.cloudpos.common.exception.UnauthorizedException;
import com.cloudpos.framework.context.TenantContextHolder;
import com.cloudpos.framework.service.TenantPackageFeatureService;
import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Restores authenticated users from JWT access tokens on each request.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final SecurityResponseWriter securityResponseWriter;
    private final TenantPackageFeatureService tenantPackageFeatureService;

    /**
     * Skips JWT parsing for endpoints that must remain usable with no or stale tokens.
     *
     * @param request current HTTP request
     * @return true when this filter should not inspect the Authorization header
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getServletPath();
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }
        return "/api/auth/login".equals(path)
            || "/api/auth/refresh".equals(path)
            || "/api/platform/tenant/register".equals(path)
            || "/c".equals(path)
            || path.startsWith("/swagger-resources/")
            || path.startsWith("/webjars/")
            || "/v2/api-docs".equals(path)
            || path.startsWith("/v3/api-docs/");
    }

    /**
     * Extracts the JWT, rebuilds the user identity and populates the security context.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param filterChain remaining filter chain
     * @throws ServletException when the filter chain fails
     * @throws IOException when request processing fails
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String authorization = request.getHeader(HeaderConstants.AUTHORIZATION);
        try {
            if (authorization != null && authorization.startsWith(HeaderConstants.BEARER_PREFIX)) {
                String token = authorization.substring(HeaderConstants.BEARER_PREFIX.length());
                LoginUser loginUser = jwtTokenProvider.buildLoginUser(token);
                if (loginUser.getTenantId() != null && TenantContextHolder.getTenantId() == null) {
                    TenantContextHolder.setTenantId(loginUser.getTenantId());
                }
                if (loginUser.getTenantId() != null
                    && loginUser.getTenantId() > 0
                    && tenantPackageFeatureService.getCurrentSnapshot(loginUser.getTenantId()) == null) {
                    throw new ForbiddenException("tenant package is disabled or expired");
                }
                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (UnauthorizedException exception) {
            SecurityContextHolder.clearContext();
            TenantContextHolder.clear();
            securityResponseWriter.write(
                response,
                HttpStatus.UNAUTHORIZED,
                ResultCode.UNAUTHORIZED.getCode(),
                exception.getMessage()
            );
            return;
        } catch (ForbiddenException exception) {
            SecurityContextHolder.clearContext();
            TenantContextHolder.clear();
            securityResponseWriter.write(
                response,
                HttpStatus.FORBIDDEN,
                ResultCode.FORBIDDEN.getCode(),
                exception.getMessage()
            );
            return;
        }
        filterChain.doFilter(request, response);
    }
}
