package com.lottery.admin.order.dto;

import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderListItemResponse(UUID id, String orderNo, UUID userId, String storeName, String gameName, int quantity, int multiple, BigDecimal totalAmount, OrderStatus orderStatus, PaymentStatus paymentStatus, Instant createdAt, Instant updatedAt) { }
