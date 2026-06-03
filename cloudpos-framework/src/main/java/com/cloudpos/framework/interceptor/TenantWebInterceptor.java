package com.cloudpos.framework.interceptor;

import com.cloudpos.common.constant.HeaderConstants;
import com.cloudpos.framework.context.TenantContextHolder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class TenantWebInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String tenantHeader = request.getHeader(HeaderConstants.TENANT_ID);
        if (tenantHeader != null && !tenantHeader.isBlank()) {
            TenantContextHolder.setTenantId(Long.valueOf(tenantHeader));
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContextHolder.clear();
    }
}
