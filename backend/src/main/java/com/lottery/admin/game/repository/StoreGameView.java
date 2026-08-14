package com.lottery.admin.game.repository;
import com.lottery.admin.game.dto.GameRuleConfig; import com.lottery.admin.game.entity.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
public interface StoreGameView { UUID getRelationId(); UUID getStoreId(); UUID getGameId(); String getGameCode(); String getGameName(); String getDescription(); GameRuleType getRuleType(); GameRuleConfig getRuleConfig(); GameStatus getGameStatus(); StoreGameStatus getStoreGameStatus(); BigDecimal getUnitPrice(); Instant getBoundAt(); }
