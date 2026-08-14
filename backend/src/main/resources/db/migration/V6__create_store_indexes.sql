CREATE INDEX idx_stores_status ON stores(status);
CREATE INDEX idx_stores_name ON stores(name);
CREATE INDEX idx_stores_created_at ON stores(created_at);
CREATE INDEX idx_store_staff_store_id ON store_staff(store_id);
CREATE INDEX idx_store_staff_user_id ON store_staff(user_id);
CREATE INDEX idx_store_staff_status ON store_staff(status);
CREATE UNIQUE INDEX uk_store_staff_active_user ON store_staff(user_id) WHERE status = 'ACTIVE';
