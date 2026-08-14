package com.lottery.admin.order.service;

import com.lottery.admin.common.api.PageResponse;
import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.order.dto.OrderDetailResponse;
import com.lottery.admin.order.dto.OrderListItemResponse;
import com.lottery.admin.order.dto.StaffOrderStatsResponse;
import com.lottery.admin.order.entity.OrderEntity;
import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.mapper.OrderMapper;
import com.lottery.admin.order.operation.OrderOperationLogRepository;
import com.lottery.admin.order.operation.OrderOperationLogResponse;
import com.lottery.admin.order.repository.OrderRepository;
import com.lottery.admin.store.permission.StorePermissionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class StaffOrderQueryService {
    public static final List<OrderStatus> PENDING_ACTION_STATUSES = List.of(OrderStatus.CREATED, OrderStatus.ACCEPTED, OrderStatus.MOCK_PAYMENT_SUBMITTED, OrderStatus.MOCK_PAYMENT_CONFIRMED, OrderStatus.PROCESSING, OrderStatus.VOUCHER_UPLOADED, OrderStatus.OFFLINE_CONFIRMATION_PENDING);
    private final StorePermissionService permissions; private final OrderRepository orders; private final OrderOperationLogRepository logs;
    public StaffOrderQueryService(StorePermissionService permissions, OrderRepository orders, OrderOperationLogRepository logs) { this.permissions = permissions; this.orders = orders; this.logs = logs; }
    @Transactional(readOnly = true)
    public PageResponse<OrderListItemResponse> list(OrderStatus status, int page, int size) { int safeSize = Math.max(1, Math.min(size, 100)); int safePage = Math.max(0, page); UUID storeId = permissions.requireCurrentStaffStoreId(); var pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt")); var result = status == null ? orders.findByStoreId(storeId, pageable) : orders.findByStoreIdAndOrderStatus(storeId, status, pageable); return PageResponse.from(result.map(OrderMapper::listItem)); }
    @Transactional(readOnly = true)
    public PageResponse<OrderListItemResponse> list(OrderStatus status, String statuses, String view, int page, int size) {
        if (statuses != null && !statuses.isBlank() && view != null && !view.isBlank()) throw new IllegalArgumentException("statuses 与 view 不能同时使用");
        List<OrderStatus> requested = parseStatuses(statuses);
        if ("PENDING_ACTION".equalsIgnoreCase(view)) requested = PENDING_ACTION_STATUSES;
        if (requested.isEmpty() && status != null) requested = List.of(status);
        int safeSize = Math.max(1, Math.min(size, 100)); int safePage = Math.max(0, page); UUID storeId = permissions.requireCurrentStaffStoreId();
        var pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = requested.isEmpty() ? orders.findByStoreId(storeId, pageable) : requested.size() == 1 ? orders.findByStoreIdAndOrderStatus(storeId, requested.get(0), pageable) : orders.findByStoreIdAndOrderStatusIn(storeId, requested, pageable);
        return PageResponse.from(result.map(OrderMapper::listItem));
    }
    @Transactional(readOnly = true)
    public StaffOrderStatsResponse stats() {
        UUID storeId = permissions.requireCurrentStaffStoreId();
        Map<OrderStatus, Long> counts = new LinkedHashMap<>();
        orders.countByStoreIdGroupByOrderStatus(storeId).forEach(x -> counts.put(x.getOrderStatus(), x.getCount()));
        long pending = PENDING_ACTION_STATUSES.stream().mapToLong(x -> counts.getOrDefault(x, 0L)).sum();
        return new StaffOrderStatsResponse(pending, counts);
    }
    private List<OrderStatus> parseStatuses(String value) {
        if (value == null || value.isBlank()) return List.of();
        return java.util.Arrays.stream(value.split(",")).map(String::trim).filter(x -> !x.isBlank()).map(OrderStatus::valueOf).distinct().toList();
    }
    @Transactional(readOnly = true)
    public OrderDetailResponse detail(UUID orderId) { UUID storeId = permissions.requireCurrentStaffStoreId(); return orders.findByIdAndStoreId(orderId, storeId).map(OrderMapper::detail).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在")); }
    @Transactional(readOnly = true)
    public List<OrderOperationLogResponse> logs(UUID orderId) { UUID storeId = permissions.requireCurrentStaffStoreId(); orders.findByIdAndStoreId(orderId, storeId).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在")); return logs.findByOrderIdOrderByCreatedAtAsc(orderId).stream().map(x -> new OrderOperationLogResponse(x.getId(), x.getOrderId(), x.getOperatorId(), x.getOperatorRole(), x.getOperationType(), x.getBeforeStatus(), x.getAfterStatus(), x.getOperationData(), x.getCreatedAt())).toList(); }
}
