CREATE TABLE tipo_equipo (
    id         UUID         PRIMARY KEY,
    tenant_id  UUID         NOT NULL REFERENCES organizacion (id),
    nombre     VARCHAR(150) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_tipo_equipo_tenant_nombre UNIQUE (tenant_id, nombre)
);

CREATE TABLE unidad_equipo (
    id             UUID        PRIMARY KEY,
    tenant_id      UUID        NOT NULL REFERENCES organizacion (id),
    tipo_equipo_id UUID        NOT NULL REFERENCES tipo_equipo (id),
    sede_id        UUID        NOT NULL REFERENCES sede (id),
    codigo         VARCHAR(50) NOT NULL,
    estado         VARCHAR(20) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_unidad_equipo_tenant_codigo UNIQUE (tenant_id, codigo),
    CONSTRAINT ck_unidad_equipo_estado CHECK (estado IN ('OPERATIVA', 'MANTENIMIENTO', 'FUERA_DE_SERVICIO', 'RETIRADA'))
);

CREATE INDEX ix_unidad_equipo_estado_sede ON unidad_equipo (estado, sede_id);
