package com.lottery.admin.selection.dto;

import com.lottery.admin.game.dto.GameRuleConfig;
import com.lottery.admin.selection.model.NormalizedSelection;

import java.math.BigDecimal;
import java.util.UUID;

public record SelectionPreviewResult(UUID storeId, String storeName, UUID gameId, String gameName,
                                     GameRuleConfig gameRule, NormalizedSelection selection,
                                     int quantity, int multiple, BigDecimal unitPrice,
                                     BigDecimal totalAmount) { }
