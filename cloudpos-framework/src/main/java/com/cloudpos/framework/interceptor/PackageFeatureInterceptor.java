package com.cloudpos.framework.interceptor;

import com.cloudpos.common.exception.ForbiddenException;
import com.cloudpos.framework.annotation.RequirePackageFeature;
import com.cloudpos.framework.security.LoginUser;
import com.cloudpos.framework.security.SecurityUtils;
import com.cloudpos.framework.service.TenantPackageFeatureService;
import com.cloudpos.framework.tenant.PackageFeatureCatalog;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Enforces tenant package feature limits before merchant and POS controllers are invoked.
 */
@Component
@RequiredArgsConstructor
public class PackageFeatureInterceptor implements HandlerInterceptor {

    private final TenantPackageFeatureService tenantPackageFeatureService;

    /**
     * Validates the current tenant package feature set against method or class annotations.
     *
     * @param handler selected MVC handler
     * @return {@code true} when the endpoint is allowed
     */
    @Override
    public boolean preHandle(javax.servlet.http.HttpServletRequest request,
                             javax.servlet.http.HttpServletResponse response,
                             Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequirePackageFeature annotation = resolveAnnotation(handlerMethod);
        if (annotation == null) {
            return true;
        }

        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser.getTenantId() == null || loginUser.getTenantId() <= 0) {
            return true;
        }

        List<String> currentFeatures = tenantPackageFeatureService.getCurrentFeatureCodes(loginUser.getTenantId());
        if (!matchesAny(annotation.anyOf(), currentFeatures) || !matchesAll(annotation.allOf(), currentFeatures)) {
            throw new ForbiddenException(buildMessage(annotation));
        }
        return true;
    }

    private RequirePackageFeature resolveAnnotation(HandlerMethod handlerMethod) {
        RequirePackageFeature methodAnnotation = AnnotatedElementUtils.findMergedAnnotation(
            handlerMethod.getMethod(),
            RequirePackageFeature.class
        );
        if (methodAnnotation != null) {
            return methodAnnotation;
        }
        return AnnotatedElementUtils.findMergedAnnotation(
            handlerMethod.getBeanType(),
            RequirePackageFeature.class
        );
    }

    private boolean matchesAny(String[] anyOf, List<String> currentFeatures) {
        if (anyOf == null || anyOf.length == 0) {
            return true;
        }
        return Arrays.stream(anyOf).anyMatch(currentFeatures::contains);
    }

    private boolean matchesAll(String[] allOf, List<String> currentFeatures) {
        if (allOf == null || allOf.length == 0) {
            return true;
        }
        return Arrays.stream(allOf).allMatch(currentFeatures::contains);
    }

    private String buildMessage(RequirePackageFeature annotation) {
        List<String> labels = Arrays.stream(annotation.anyOf())
            .filter(PackageFeatureCatalog::isValidCode)
            .map(PackageFeatureCatalog::labelOf)
            .collect(Collectors.toList());
        labels.addAll(Arrays.stream(annotation.allOf())
            .filter(PackageFeatureCatalog::isValidCode)
            .filter(code -> !labels.contains(PackageFeatureCatalog.labelOf(code)))
            .map(PackageFeatureCatalog::labelOf)
            .collect(Collectors.toList()));
        if (labels.isEmpty()) {
            return "current package does not include this capability";
        }
        return "current package does not include: " + String.join(" / ", labels);
    }
}
