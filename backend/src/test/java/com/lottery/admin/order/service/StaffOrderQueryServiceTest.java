package com.lottery.admin.order.service;

import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.operation.OrderOperationLogRepository;
import com.lottery.admin.order.repository.OrderRepository;
import com.lottery.admin.order.repository.OrderStatusCount;
import com.lottery.admin.store.permission.StorePermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StaffOrderQueryServiceTest {
    private final UUID storeId = UUID.randomUUID();
    private StorePermissionService permissions;
    private OrderRepository orders;
    private StaffOrderQueryService service;

    @BeforeEach void setUp() {
        permissions = mock(StorePermissionService.class); orders = mock(OrderRepository.class);
        service = new StaffOrderQueryService(permissions, orders, mock(OrderOperationLogRepository.class));
        when(permissions.requireCurrentStaffStoreId()).thenReturn(storeId);
    }

    @Test void pendingActionUsesSingleStoreScopedInQueryAndExcludesWaitingAndTerminalStates() {
        when(orders.findByStoreIdAndOrderStatusIn(eq(storeId), eq(StaffOrderQueryService.PENDING_ACTION_STATUSES), any())).thenReturn(new PageImpl<>(List.of()));
        service.list(null, null, "PENDING_ACTION", 0, 20);
        verify(orders).findByStoreIdAndOrderStatusIn(eq(storeId), eq(StaffOrderQueryService.PENDING_ACTION_STATUSES), any());
        verify(orders, never()).findByStoreId(any(), any());
        assertThat(StaffOrderQueryService.PENDING_ACTION_STATUSES).doesNotContain(OrderStatus.MOCK_PAYMENT_PENDING, OrderStatus.COMPLETED, OrderStatus.REJECTED, OrderStatus.CANCELLED);
    }

    @Test void multiStatusQueryKeepsDatabasePagination() {
        when(orders.findByStoreIdAndOrderStatusIn(eq(storeId), anyList(), any())).thenReturn(new PageImpl<>(List.of()));
        service.list(null, "CREATED,ACCEPTED,MOCK_PAYMENT_SUBMITTED", null, 2, 10);
        verify(orders).findByStoreIdAndOrderStatusIn(eq(storeId), eq(List.of(OrderStatus.CREATED, OrderStatus.ACCEPTED, OrderStatus.MOCK_PAYMENT_SUBMITTED)), argThat(p -> p.getPageNumber() == 2 && p.getPageSize() == 10));
    }

    @Test void statsCountsOnlyCurrentStoreAndPendingStatuses() {
        OrderStatusCount created = count(OrderStatus.CREATED, 2); OrderStatusCount waiting = count(OrderStatus.MOCK_PAYMENT_PENDING, 5); OrderStatusCount completed = count(OrderStatus.COMPLETED, 7);
        when(orders.countByStoreIdGroupByOrderStatus(storeId)).thenReturn(List.of(created, waiting, completed));
        var stats = service.stats();
        assertThat(stats.pendingAction()).isEqualTo(2); assertThat(stats.statuses()).containsEntry(OrderStatus.MOCK_PAYMENT_PENDING, 5L);
        verify(orders).countByStoreIdGroupByOrderStatus(storeId);
    }

    private OrderStatusCount count(OrderStatus status, long value) { return new OrderStatusCount() { public OrderStatus getOrderStatus() { return status; } public long getCount() { return value; } }; }
}
