CREATE INDEX idx_orders_user_created_at ON orders(user_id, created_at DESC);
CREATE INDEX idx_orders_store_created_at ON orders(store_id, created_at DESC);
CREATE INDEX idx_orders_status_created_at ON orders(order_status, created_at DESC);
CREATE INDEX idx_orders_created_at ON orders(created_at DESC);
CREATE INDEX idx_idempotency_created_at ON idempotency_records(created_at);
