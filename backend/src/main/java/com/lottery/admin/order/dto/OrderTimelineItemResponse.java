package com.lottery.admin.order.dto;

import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.statemachine.OrderOperation;
import java.time.Instant;

public record OrderTimelineItemResponse(OrderOperation operationType, OrderStatus beforeStatus, OrderStatus afterStatus, Instant createdAt) { }
