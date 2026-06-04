package com.cloudpos.framework.context;

/**
 * Stores the current tenant identifier for the lifetime of a single request thread.
 */
public final class TenantContextHolder {

    private static final ThreadLocal<Long> TENANT_CONTEXT = new ThreadLocal<>();

    private TenantContextHolder() {
    }

    /**
     * Binds the tenant identifier to the current request thread.
     *
     * @param tenantId current tenant identifier
     */
    public static void setTenantId(Long tenantId) {
        TENANT_CONTEXT.set(tenantId);
    }

    /**
     * Returns the tenant identifier currently bound to the request thread.
     *
     * @return current tenant identifier, or {@code null} when absent
     */
    public static Long getTenantId() {
        return TENANT_CONTEXT.get();
    }

    /**
     * Clears the tenant identifier after request completion.
     */
    public static void clear() {
        TENANT_CONTEXT.remove();
    }
}
