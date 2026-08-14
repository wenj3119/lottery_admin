package com.lottery.admin.order.dto;

import com.lottery.admin.game.dto.GameRuleConfig;
import com.lottery.admin.order.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

 public record OrderDetailResponse(UUID id, String orderNo, UUID userId, UUID storeId, String storeNameSnapshot, UUID gameId, String gameNameSnapshot, GameRuleConfig gameRuleSnapshot, OrderSelectionSnapshot selectionSnapshot, int quantity, int multiple, BigDecimal unitPrice, BigDecimal totalAmount, OrderStatus orderStatus, PaymentStatus paymentStatus, String cancelReason, Instant cancelledAt, UUID acceptedBy, Instant acceptedAt, String rejectReason, Instant rejectedAt, Instant mockPaymentPendingAt, Instant mockPaymentSubmittedAt, Instant mockPaymentConfirmedAt, UUID mockPaymentConfirmedBy, Instant processingStartedAt, UUID processingStartedBy, Instant voucherUploadedAt, UUID voucherUploadedBy, Instant offlineConfirmationPendingAt, UUID offlineConfirmationSetBy, Instant completedAt, UUID completedBy, Instant createdAt, Instant updatedAt) { }
