package com.cloudpos.framework.config;

import com.cloudpos.framework.interceptor.TenantWebInterceptor;
import com.cloudpos.framework.interceptor.PackageFeatureInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registers MVC interceptors shared by the services.
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final TenantWebInterceptor tenantWebInterceptor;
    private final PackageFeatureInterceptor packageFeatureInterceptor;

    /**
     * Registers the tenant header interceptor for every request.
     *
     * @param registry Spring MVC interceptor registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tenantWebInterceptor).addPathPatterns("/**");
        registry.addInterceptor(packageFeatureInterceptor).addPathPatterns("/**");
    }
}
