package com.deskmedia.config.mybatis;

public class TenantContext {
    private static final ThreadLocal<Boolean> IGNORE_TENANT = ThreadLocal.withInitial(() -> true);

    public static void setIgnoreTenant(boolean ignore) {
        IGNORE_TENANT.set(ignore);
    }

    public static boolean isIgnoreTenant() {
        return IGNORE_TENANT.get();
    }

    public static void clear() {
        IGNORE_TENANT.remove();
    }
}
