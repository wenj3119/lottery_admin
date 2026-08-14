package com.lottery.admin.order.dto;

import com.lottery.admin.order.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(UUID id, String orderNo, UUID storeId, String storeName, UUID gameId, String gameName, OrderSelectionSnapshot selection, int quantity, int multiple, BigDecimal unitPrice, BigDecimal totalAmount, OrderStatus orderStatus, PaymentStatus paymentStatus, String cancelReason, Instant cancelledAt, Instant createdAt, Instant updatedAt) { }
