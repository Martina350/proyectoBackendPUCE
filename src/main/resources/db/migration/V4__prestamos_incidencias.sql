CREATE TABLE prestamo (
    id            UUID        PRIMARY KEY,
    tenant_id     UUID        NOT NULL REFERENCES organizacion (id),
    reserva_id    UUID        NOT NULL REFERENCES reserva (id),
    entregado_por UUID        NOT NULL REFERENCES usuario (id),
    fecha_entrega TIMESTAMPTZ NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,
    -- Una reserva se entrega una sola vez.
    CONSTRAINT uk_prestamo_reserva UNIQUE (reserva_id)
);

CREATE TABLE devolucion (
    id               UUID        PRIMARY KEY,
    tenant_id        UUID        NOT NULL REFERENCES organizacion (id),
    prestamo_id      UUID        NOT NULL REFERENCES prestamo (id),
    registrada_por   UUID        NOT NULL REFERENCES usuario (id),
    fecha_devolucion TIMESTAMPTZ NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_devolucion_prestamo ON devolucion (prestamo_id);

CREATE TABLE devolucion_item (
    id            UUID         PRIMARY KEY,
    tenant_id     UUID         NOT NULL REFERENCES organizacion (id),
    devolucion_id UUID         NOT NULL REFERENCES devolucion (id),
    prestamo_id   UUID         NOT NULL REFERENCES prestamo (id),
    unidad_id     UUID         NOT NULL REFERENCES unidad_equipo (id),
    condicion     VARCHAR(20)  NOT NULL,
    observacion   VARCHAR(500),
    created_at    TIMESTAMPTZ  NOT NULL,
    updated_at    TIMESTAMPTZ  NOT NULL,
    CONSTRAINT ck_devolucion_item_condicion CHECK (condicion IN ('OK', 'FALTANTE', 'DANADO')),
    -- Un item de un préstamo se devuelve una sola vez, aun con peticiones concurrentes.
    CONSTRAINT uk_devolucion_item_prestamo_unidad UNIQUE (prestamo_id, unidad_id)
);

CREATE INDEX ix_devolucion_item_devolucion ON devolucion_item (devolucion_id);

CREATE TABLE incidencia (
    id             UUID          PRIMARY KEY,
    tenant_id      UUID          NOT NULL REFERENCES organizacion (id),
    unidad_id      UUID          NOT NULL REFERENCES unidad_equipo (id),
    descripcion    VARCHAR(1000) NOT NULL,
    registrada_por UUID          NOT NULL REFERENCES usuario (id),
    created_at     TIMESTAMPTZ   NOT NULL,
    updated_at     TIMESTAMPTZ   NOT NULL
);

CREATE INDEX ix_incidencia_unidad ON incidencia (unidad_id);
