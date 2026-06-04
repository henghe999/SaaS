package com.cloudpos.framework.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares tenant package feature requirements for merchant and POS endpoints.
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePackageFeature {

    /**
     * Feature codes where any one match is sufficient.
     *
     * @return accepted feature codes
     */
    String[] anyOf() default {};

    /**
     * Feature codes where every code must be present.
     *
     * @return required feature codes
     */
    String[] allOf() default {};
}
