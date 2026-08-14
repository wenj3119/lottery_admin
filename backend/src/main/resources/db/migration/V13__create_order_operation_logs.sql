CREATE TABLE order_operation_logs (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id),
    operator_id UUID NOT NULL REFERENCES users(id),
    operator_role VARCHAR(40) NOT NULL,
    operation_type VARCHAR(60) NOT NULL,
    before_status VARCHAR(40) NOT NULL,
    after_status VARCHAR(40) NOT NULL,
    operation_data JSONB,
    ip_address VARCHAR(80),
    user_agent VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL
);
