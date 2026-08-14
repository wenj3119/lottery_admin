CREATE INDEX idx_orders_store_status_created_at ON orders(store_id, order_status, created_at DESC);
CREATE INDEX idx_order_operation_logs_order_created_at ON order_operation_logs(order_id, created_at);
