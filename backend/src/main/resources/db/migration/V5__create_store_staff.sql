CREATE TABLE store_staff (
 id UUID PRIMARY KEY, store_id UUID NOT NULL REFERENCES stores(id), user_id UUID NOT NULL REFERENCES users(id), status VARCHAR(30) NOT NULL,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0,
 CONSTRAINT uk_store_staff_store_user UNIQUE(store_id, user_id)
);
