CREATE TABLE store_games (
 id UUID PRIMARY KEY, store_id UUID NOT NULL REFERENCES stores(id), game_id UUID NOT NULL REFERENCES selection_games(id),
 status VARCHAR(30) NOT NULL, created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0,
 CONSTRAINT uk_store_games_store_game UNIQUE(store_id, game_id)
);
CREATE INDEX idx_store_games_store_id ON store_games(store_id);
CREATE INDEX idx_store_games_game_id ON store_games(game_id);
CREATE INDEX idx_store_games_status ON store_games(status);
