CREATE TABLE order_vouchers (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE REFERENCES orders(id),
    original_object_key VARCHAR(500) NOT NULL,
    watermarked_object_key VARCHAR(500) NOT NULL,
    original_file_name VARCHAR(255),
    content_type VARCHAR(80) NOT NULL,
    file_size BIGINT NOT NULL,
    image_width INTEGER NOT NULL,
    image_height INTEGER NOT NULL,
    sha256 VARCHAR(64) NOT NULL,
    uploaded_by UUID NOT NULL REFERENCES users(id),
    uploaded_at TIMESTAMPTZ NOT NULL,
    description VARCHAR(200),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL
);
