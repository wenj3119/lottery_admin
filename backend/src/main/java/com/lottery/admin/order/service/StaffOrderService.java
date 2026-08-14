package com.lottery.admin.order.service;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.order.dto.OrderDetailResponse;
import com.lottery.admin.order.dto.RejectOrderRequest;
import com.lottery.admin.order.entity.OrderEntity;
import com.lottery.admin.order.mapper.OrderMapper;
import com.lottery.admin.order.operation.OrderOperationLogService;
import com.lottery.admin.order.repository.OrderRepository;
import com.lottery.admin.order.statemachine.OrderOperation;
import com.lottery.admin.security.context.UserContext;
import com.lottery.admin.store.permission.StorePermissionService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.UUID;

@Service
public class StaffOrderService {
    private final StorePermissionService permissions; private final OrderRepository orders; private final UserContext userContext; private final OrderOperationService operations;
    public StaffOrderService(StorePermissionService permissions, OrderRepository orders, UserContext userContext, OrderOperationService operations) { this.permissions = permissions; this.orders = orders; this.userContext = userContext; this.operations = operations; }
    @Transactional public OrderDetailResponse accept(UUID id) { return apply(id, OrderOperation.STAFF_ACCEPT, Map.of(), true); }
    @Transactional public OrderDetailResponse reject(UUID id, RejectOrderRequest request) { return apply(id, OrderOperation.STAFF_REJECT, Map.of("reason", request.reason()), true); }
    @Transactional public OrderDetailResponse requestMockPayment(UUID id) { return apply(id, OrderOperation.ENTER_MOCK_PAYMENT_PENDING, Map.of(), true); }
    @Transactional public OrderDetailResponse confirmMockPayment(UUID id) { return apply(id, OrderOperation.STAFF_CONFIRM_MOCK_PAYMENT, Map.of(), true); }
    @Transactional public OrderDetailResponse startProcessing(UUID id) { return apply(id, OrderOperation.STAFF_START_PROCESSING, Map.of(), true); }
    private OrderDetailResponse apply(UUID id, OrderOperation operation, Map<String, Object> data, boolean activeStore) { UUID storeId = (activeStore ? permissions.requireCurrentActiveStaffStore() : permissions.requireCurrentStaffStore()).getId(); OrderEntity order = orders.findByIdAndStoreId(id, storeId).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在")); try { operations.transition(order, operation, data); return OrderMapper.detail(orders.save(order)); } catch (ObjectOptimisticLockingFailureException e) { throw OrderOperationService.optimisticLock(); } }
}
