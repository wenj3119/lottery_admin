package com.lottery.admin.game.dto;
import com.lottery.admin.game.entity.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
public record StoreGameResponse(UUID relationId,UUID storeId,UUID gameId,String gameCode,String gameName,String description,GameRuleType ruleType,GameRuleConfig ruleConfig,GameStatus gameStatus,StoreGameStatus storeGameStatus,BigDecimal unitPrice,Instant boundAt) { }
