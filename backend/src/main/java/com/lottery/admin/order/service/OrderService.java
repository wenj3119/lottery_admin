package com.lottery.admin.order.service;

import com.lottery.admin.common.exception.*;
import com.lottery.admin.order.dto.*;
import com.lottery.admin.order.entity.*;
import com.lottery.admin.order.idempotency.IdempotencyService;
import com.lottery.admin.order.mapper.OrderMapper;
import com.lottery.admin.order.number.OrderNoGenerator;
import com.lottery.admin.order.statemachine.OrderOperation;
import com.lottery.admin.order.statemachine.OrderStateMachine;
import com.lottery.admin.order.repository.OrderRepository;
import com.lottery.admin.security.context.UserContext;
import com.lottery.admin.selection.dto.SelectionPreviewResult;
import com.lottery.admin.selection.service.SelectionPreviewService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Map;
import java.time.Instant;
import java.util.UUID;

@Service
public class OrderService {
    private final UserContext userContext; private final SelectionPreviewService previewService; private final OrderRepository orders; private final IdempotencyService idempotency; private final OrderNoGenerator orderNoGenerator; private final OrderStateMachine stateMachine; private final OrderOperationService operationService;
    @Autowired public OrderService(UserContext userContext, SelectionPreviewService previewService, OrderRepository orders, IdempotencyService idempotency, OrderNoGenerator orderNoGenerator, OrderStateMachine stateMachine, OrderOperationService operationService) { this.userContext = userContext; this.previewService = previewService; this.orders = orders; this.idempotency = idempotency; this.orderNoGenerator = orderNoGenerator; this.stateMachine = stateMachine; this.operationService = operationService; }

    @Transactional
    public OrderResponse create(CreateOrderRequest request, String key) {
        UUID userId = userContext.requireUserId(); String validKey = idempotency.requireValidKey(key);
        SelectionPreviewResult result = previewService.previewResult(request.storeId(), request.gameId(), request.selection()); String hash = idempotency.requestHash(result);
        IdempotencyService.IdempotencyClaim claim;
        try { claim = idempotency.claim(userId, validKey, hash); } catch (DataIntegrityViolationException duplicate) { claim = idempotency.find(userId, validKey).map(record -> { if (!record.getRequestHash().equals(hash)) throw new BusinessException(ErrorCode.IDEMPOTENCY_CONFLICT, "Idempotency-Key 已用于其他请求"); return new IdempotencyService.IdempotencyClaim(false, record.getResourceId()); }).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_CREATE_FAILED, "订单幂等记录创建失败")); }
        if (!claim.owner()) { if (claim.resourceId() == null) throw new BusinessException(ErrorCode.ORDER_CREATE_FAILED, "订单请求仍在处理中，请稍后重试"); return orders.findByIdAndUserId(claim.resourceId(), userId).map(OrderMapper::response).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_CREATE_FAILED, "幂等订单不存在")); }
        try { OrderEntity order = orders.save(OrderMapper.fromPreview(userId, orderNoGenerator.next(), result)); idempotency.complete(userId, validKey, order.getId()); return OrderMapper.response(order); } catch (RuntimeException failure) { idempotency.release(userId, validKey); throw failure; }
    }

    @Transactional
    public OrderDetailResponse cancel(UUID orderId, CancelOrderRequest request) {
        UUID userId = userContext.requireUserId(); OrderEntity order = orders.findByIdAndUserId(orderId, userId).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在"));
        if (order.getOrderStatus() == OrderStatus.CANCELLED) return OrderMapper.detail(order);
        try { stateMachine.transition(order.getOrderStatus(), OrderOperation.USER_CANCEL); } catch (BusinessException e) { throw new BusinessException(ErrorCode.ORDER_CANCEL_NOT_ALLOWED, "当前订单状态不允许取消"); }
        try { if (operationService == null) { order.setOrderStatus(OrderStatus.CANCELLED); order.setCancelReason(request == null ? null : request.reason()); order.setCancelledAt(Instant.now()); } else operationService.transition(order, OrderOperation.USER_CANCEL, request == null ? Map.of() : Map.of("reason", request.reason())); return OrderMapper.detail(orders.save(order)); } catch (ObjectOptimisticLockingFailureException e) { throw new BusinessException(ErrorCode.ORDER_VERSION_CONFLICT, "订单已被其他操作更新，请刷新后重试"); }
    }

    @Transactional
    public OrderDetailResponse submitMockPayment(UUID orderId) {
        UUID userId = userContext.requireUserId(); OrderEntity order = orders.findByIdAndUserId(orderId, userId).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在"));
        try { operationService.transition(order, OrderOperation.USER_SUBMIT_MOCK_PAYMENT, Map.of()); return OrderMapper.detail(orders.save(order)); } catch (ObjectOptimisticLockingFailureException e) { throw OrderOperationService.optimisticLock(); }
    }
}
