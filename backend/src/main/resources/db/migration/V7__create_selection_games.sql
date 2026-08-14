CREATE TABLE selection_games (
 id UUID PRIMARY KEY, name VARCHAR(120) NOT NULL, code VARCHAR(40) NOT NULL UNIQUE, description TEXT,
 rule_type VARCHAR(30) NOT NULL, rule_config JSONB NOT NULL, unit_price NUMERIC(12,2) NOT NULL,
 status VARCHAR(30) NOT NULL, created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_selection_games_status ON selection_games(status);
CREATE INDEX idx_selection_games_name ON selection_games(name);
CREATE INDEX idx_selection_games_created_at ON selection_games(created_at);
