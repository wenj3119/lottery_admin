ALTER TABLE orders
    ADD COLUMN accepted_by UUID REFERENCES users(id),
    ADD COLUMN accepted_at TIMESTAMPTZ,
    ADD COLUMN reject_reason VARCHAR(200),
    ADD COLUMN rejected_at TIMESTAMPTZ,
    ADD COLUMN mock_payment_pending_at TIMESTAMPTZ,
    ADD COLUMN mock_payment_submitted_at TIMESTAMPTZ,
    ADD COLUMN mock_payment_confirmed_at TIMESTAMPTZ,
    ADD COLUMN mock_payment_confirmed_by UUID REFERENCES users(id),
    ADD COLUMN processing_started_at TIMESTAMPTZ,
    ADD COLUMN processing_started_by UUID REFERENCES users(id);
