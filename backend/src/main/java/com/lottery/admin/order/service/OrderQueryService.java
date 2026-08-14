package com.lottery.admin.order.service;

import com.lottery.admin.common.api.PageResponse;
import com.lottery.admin.common.exception.*;
import com.lottery.admin.order.dto.*;
import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.mapper.OrderMapper;
import com.lottery.admin.order.repository.OrderRepository;
import com.lottery.admin.order.operation.OrderOperationLogRepository;
import com.lottery.admin.security.context.UserContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.UUID;

@Service
public class OrderQueryService {
    private final UserContext userContext; private final OrderRepository orders; private final OrderOperationLogRepository logs;
    @Autowired public OrderQueryService(UserContext userContext, OrderRepository orders, OrderOperationLogRepository logs) { this.userContext = userContext; this.orders = orders; this.logs = logs; }
    public OrderQueryService(UserContext userContext, OrderRepository orders) { this(userContext, orders, null); }
    @Transactional(readOnly = true)
    public PageResponse<OrderListItemResponse> list(OrderStatus status, int page, int size) { if (page < 0 || size < 1 || size > 100) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "分页参数不正确"); UUID userId = userContext.requireUserId(); var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")); var result = status == null ? orders.findByUserId(userId, pageable) : orders.findByUserIdAndOrderStatus(userId, status, pageable); return PageResponse.from(result.map(OrderMapper::listItem)); }
    @Transactional(readOnly = true)
    public OrderDetailResponse detail(UUID orderId) { return orders.findByIdAndUserId(orderId, userContext.requireUserId()).map(OrderMapper::detail).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在")); }
    @Transactional(readOnly = true)
    public OrderDetailTimelineResponse timeline(UUID orderId) { UUID userId = userContext.requireUserId(); orders.findByIdAndUserId(orderId, userId).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在")); if (logs == null) return new OrderDetailTimelineResponse(java.util.List.of()); return new OrderDetailTimelineResponse(logs.findByOrderIdOrderByCreatedAtAsc(orderId).stream().map(x -> new OrderTimelineItemResponse(x.getOperationType(), x.getBeforeStatus(), x.getAfterStatus(), x.getCreatedAt())).toList()); }
}
