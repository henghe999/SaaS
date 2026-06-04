package com.cloudpos.framework.interceptor;

import com.cloudpos.common.constant.HeaderConstants;
import com.cloudpos.framework.context.TenantContextHolder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Loads the tenant context from the incoming request header.
 */
@Component
public class TenantWebInterceptor implements HandlerInterceptor {

    /**
     * Resolves the tenant identifier before request handling.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param handler selected handler
     * @return always {@code true}
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String tenantHeader = request.getHeader(HeaderConstants.TENANT_ID);
        if (tenantHeader != null && !tenantHeader.isBlank()) {
            TenantContextHolder.setTenantId(Long.valueOf(tenantHeader));
        }
        return true;
    }

    /**
     * Clears the tenant context after request completion.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param handler selected handler
     * @param ex request exception when present
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContextHolder.clear();
    }
}
