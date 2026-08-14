package com.lottery.admin.order.dto;

import com.lottery.admin.order.entity.OrderStatus;
import java.util.Map;

public record StaffOrderStatsResponse(long pendingAction, Map<OrderStatus, Long> statuses) {}
