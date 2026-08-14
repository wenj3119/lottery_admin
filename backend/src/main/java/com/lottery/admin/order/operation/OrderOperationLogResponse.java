package com.lottery.admin.order.operation;

import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.statemachine.OrderOperation;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record OrderOperationLogResponse(UUID id, UUID orderId, UUID operatorId, String operatorRole, OrderOperation operationType, OrderStatus beforeStatus, OrderStatus afterStatus, Map<String, Object> operationData, Instant createdAt) { }
