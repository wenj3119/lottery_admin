CREATE TABLE stores (
 id UUID PRIMARY KEY, name VARCHAR(120) NOT NULL, code VARCHAR(40) NOT NULL UNIQUE, description TEXT,
 address_text VARCHAR(300), contact_name VARCHAR(80), contact_phone VARCHAR(30), status VARCHAR(30) NOT NULL,
 demo_qr_code_url VARCHAR(500), created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);
