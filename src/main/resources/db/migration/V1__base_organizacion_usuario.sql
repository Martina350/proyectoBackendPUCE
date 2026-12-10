CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE organizacion (
    id         UUID         PRIMARY KEY,
    codigo     VARCHAR(30)  NOT NULL,
    nombre     VARCHAR(150) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_organizacion_codigo UNIQUE (codigo)
);

CREATE TABLE sede (
    id         UUID         PRIMARY KEY,
    tenant_id  UUID         NOT NULL REFERENCES organizacion (id),
    nombre     VARCHAR(150) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_sede_tenant_nombre UNIQUE (tenant_id, nombre)
);

CREATE TABLE usuario (
    id              UUID         PRIMARY KEY,
    organizacion_id UUID         REFERENCES organizacion (id),
    email           VARCHAR(255) NOT NULL,
    password_hash   VARCHAR(100) NOT NULL,
    rol             VARCHAR(20)  NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_at      TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_usuario_organizacion_email UNIQUE (organizacion_id, email),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('SUPERADMIN', 'ADMIN_ORG', 'ENCARGADO', 'SOLICITANTE'))
);

-- Postgres trata los NULL como distintos: este índice evita SUPERADMIN con email repetido.
CREATE UNIQUE INDEX uk_usuario_superadmin_email ON usuario (email) WHERE organizacion_id IS NULL;
