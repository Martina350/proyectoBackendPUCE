CREATE TABLE reserva (
    id             UUID        PRIMARY KEY,
    tenant_id      UUID        NOT NULL REFERENCES organizacion (id),
    solicitante_id UUID        NOT NULL REFERENCES usuario (id),
    estado         VARCHAR(20) NOT NULL,
    inicio         TIMESTAMPTZ NOT NULL,
    fin            TIMESTAMPTZ NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_reserva_estado CHECK (estado IN ('CONFIRMADA', 'ENTREGADA', 'CERRADA', 'CANCELADA')),
    CONSTRAINT ck_reserva_rango CHECK (fin > inicio)
);

CREATE INDEX ix_reserva_solicitante ON reserva (solicitante_id);

CREATE TABLE reserva_item (
    id                UUID        PRIMARY KEY,
    tenant_id         UUID        NOT NULL REFERENCES organizacion (id),
    reserva_id        UUID        NOT NULL REFERENCES reserva (id),
    unidad_id         UUID        NOT NULL REFERENCES unidad_equipo (id),
    inicio            TIMESTAMPTZ NOT NULL,
    fin               TIMESTAMPTZ NOT NULL,
    activo            BOOLEAN     NOT NULL,
    requiere_revision BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_reserva_item_rango CHECK (fin > inicio),
    -- Rango [inicio, fin): dos reservas consecutivas no chocan.
    CONSTRAINT ex_reserva_item_sin_solapamiento
        EXCLUDE USING gist (unidad_id WITH =, tstzrange(inicio, fin) WITH &&) WHERE (activo)
);

CREATE INDEX ix_reserva_item_reserva ON reserva_item (reserva_id);
