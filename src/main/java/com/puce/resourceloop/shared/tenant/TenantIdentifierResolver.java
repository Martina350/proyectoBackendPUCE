package com.puce.resourceloop.shared.tenant;

import java.util.UUID;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/** Entrega a Hibernate el tenant actual; sin tenant devuelve un UUID reservado sin datos. */
@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<UUID> {

    /** Tenant reservado: ninguna fila lo usa, así que una consulta sin tenant no devuelve nada. */
    public static final UUID SIN_TENANT = new UUID(0L, 0L);

    @Override
    public UUID resolveCurrentTenantIdentifier() {
        UUID tenant = TenantContext.get();
        return tenant != null ? tenant : SIN_TENANT;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return false;
    }
}
