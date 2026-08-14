ALTER TABLE orders
    ADD COLUMN voucher_uploaded_at TIMESTAMPTZ,
    ADD COLUMN voucher_uploaded_by UUID REFERENCES users(id),
    ADD COLUMN offline_confirmation_pending_at TIMESTAMPTZ,
    ADD COLUMN offline_confirmation_set_by UUID REFERENCES users(id),
    ADD COLUMN completed_at TIMESTAMPTZ,
    ADD COLUMN completed_by UUID REFERENCES users(id);
