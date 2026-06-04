package com.cloudpos.common.constant;

/**
 * HTTP header constants used across the CloudPOS services.
 */
public final class HeaderConstants {

    public static final String AUTHORIZATION = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String TENANT_ID = "X-Tenant-Id";
    public static final String REQUEST_ID = "X-Request-Id";

    private HeaderConstants() {
    }
}
