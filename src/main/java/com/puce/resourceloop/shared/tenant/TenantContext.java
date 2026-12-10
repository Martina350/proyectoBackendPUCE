package com.puce.resourceloop.shared.tenant;

import java.util.UUID;

/** Guarda el tenant de la petición en curso en un ThreadLocal. */
public final class TenantContext {

    private static final ThreadLocal<UUID> ACTUAL = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID tenantId) {
        ACTUAL.set(tenantId);
    }

    public static UUID get() {
        return ACTUAL.get();
    }

    public static void clear() {
        ACTUAL.remove();
    }
}
