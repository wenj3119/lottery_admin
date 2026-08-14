package com.lottery.admin.game.dto;
import com.lottery.admin.game.entity.*; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
public record GameDetailResponse(UUID id,String name,String code,String description,GameRuleType ruleType,GameRuleConfig ruleConfig,BigDecimal unitPrice,GameStatus status,Instant createdAt,Instant updatedAt,long storeCount,long enabledStoreCount) { }
