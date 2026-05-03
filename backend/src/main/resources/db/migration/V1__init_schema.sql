CREATE TABLE broker_accounts (
    id BIGSERIAL PRIMARY KEY,
    vendor VARCHAR(32) NOT NULL,
    user_label VARCHAR(128) NOT NULL DEFAULT 'default',
    access_token_enc BYTEA NOT NULL,
    refresh_token_enc BYTEA,
    token_expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_broker_accounts_vendor_label UNIQUE (vendor, user_label)
);

CREATE TABLE trade_proposals (
    id BIGSERIAL PRIMARY KEY,
    vendor VARCHAR(32) NOT NULL,
    instrument_token VARCHAR(256) NOT NULL,
    trading_symbol VARCHAR(128),
    side VARCHAR(8) NOT NULL,
    quantity INT NOT NULL,
    product VARCHAR(8) NOT NULL,
    order_type VARCHAR(16) NOT NULL,
    limit_price NUMERIC(19, 4),
    rationale TEXT,
    confidence NUMERIC(8, 6),
    status VARCHAR(32) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    vendor_order_id VARCHAR(128),
    execution_error TEXT,
    executed_at TIMESTAMPTZ
);

CREATE INDEX idx_trade_proposals_status ON trade_proposals (status);
CREATE INDEX idx_trade_proposals_created ON trade_proposals (created_at DESC);

CREATE TABLE proposal_audit (
    id BIGSERIAL PRIMARY KEY,
    proposal_id BIGINT NOT NULL REFERENCES trade_proposals (id) ON DELETE CASCADE,
    action VARCHAR(32) NOT NULL,
    detail TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
