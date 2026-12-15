CREATE TABLE evento_auditoria (
    id         UUID         PRIMARY KEY,
    tenant_id  UUID         NOT NULL REFERENCES organizacion (id),
    actor_id   UUID         REFERENCES usuario (id),
    accion     VARCHAR(50)  NOT NULL,
    entidad    VARCHAR(50)  NOT NULL,
    entidad_id UUID         NOT NULL,
    detalle    VARCHAR(1000),
    fecha      TIMESTAMPTZ  NOT NULL
);

CREATE INDEX ix_evento_auditoria_tenant_fecha ON evento_auditoria (tenant_id, fecha DESC);
CREATE INDEX ix_evento_auditoria_entidad ON evento_auditoria (tenant_id, entidad, entidad_id);

-- El historial es inmutable: ninguna sesión puede modificar ni borrar eventos.
CREATE FUNCTION rechazar_modificacion_auditoria() RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    RAISE EXCEPTION 'evento_auditoria es inmutable: % no permitido', TG_OP;
END;
$$;

CREATE TRIGGER tr_evento_auditoria_inmutable
    BEFORE UPDATE OR DELETE ON evento_auditoria
    FOR EACH ROW EXECUTE FUNCTION rechazar_modificacion_auditoria();
