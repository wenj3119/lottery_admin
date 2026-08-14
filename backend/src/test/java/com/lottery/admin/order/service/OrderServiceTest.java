package com.lottery.admin.order.service;

import com.lottery.admin.game.dto.*;
import com.lottery.admin.order.dto.*;
import com.lottery.admin.order.entity.*;
import com.lottery.admin.order.idempotency.IdempotencyService;
import com.lottery.admin.order.number.OrderNoGenerator;
import com.lottery.admin.order.repository.OrderRepository;
import com.lottery.admin.order.statemachine.OrderStateMachine;
import com.lottery.admin.security.context.UserContext;
import com.lottery.admin.selection.dto.SelectionPreviewRequest;
import com.lottery.admin.selection.dto.SelectionPreviewResult;
import com.lottery.admin.selection.model.*;
import com.lottery.admin.selection.service.SelectionPreviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    private final UUID userId = UUID.randomUUID(), storeId = UUID.randomUUID(), gameId = UUID.randomUUID();
    private UserContext userContext; private SelectionPreviewService preview; private OrderRepository orders; private IdempotencyService idempotency; private OrderService service; private SelectionPreviewResult result;
    @BeforeEach void setUp() { userContext = mock(UserContext.class); preview = mock(SelectionPreviewService.class); orders = mock(OrderRepository.class); idempotency = mock(IdempotencyService.class); when(userContext.requireUserId()).thenReturn(userId); result = new SelectionPreviewResult(storeId, "Store Snapshot", gameId, "Game Snapshot", new GameRuleConfig(List.of(new NumberGroupRule("A", "A", 1, 10, 2, false)), 5), new NormalizedSelection(List.of(new NormalizedSelectionSet(List.of(new NormalizedSelectionGroup("A", List.of(1, 2)))))), 1, 2, new BigDecimal("2.00"), new BigDecimal("4.00")); service = new OrderService(userContext, preview, orders, idempotency, new OrderNoGenerator(), new OrderStateMachine(), null); when(idempotency.requireValidKey("key-1234")).thenReturn("key-1234"); when(idempotency.requestHash(result)).thenReturn("hash"); when(idempotency.claim(userId, "key-1234", "hash")).thenReturn(new IdempotencyService.IdempotencyClaim(true, null)); when(preview.previewResult(eq(storeId), eq(gameId), any())).thenReturn(result); when(orders.save(any())).thenAnswer(invocation -> invocation.getArgument(0)); }
    @Test void createsCreatedOrderFromPreviewAndSnapshots() { var response = service.create(new CreateOrderRequest(storeId, gameId, new SelectionPreviewRequest(List.of(), 2)), "key-1234"); assertThat(response.orderStatus()).isEqualTo(OrderStatus.CREATED); assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.NOT_REQUIRED); assertThat(response.totalAmount()).isEqualByComparingTo("4.00"); verify(preview).previewResult(eq(storeId), eq(gameId), any()); verify(idempotency).complete(eq(userId), eq("key-1234"), any()); }
    @Test void sameKeyAndHashReturnsExistingOrder() { UUID resourceId = UUID.randomUUID(); OrderEntity existing = new OrderEntity(); existing.setOrderNo("DM-existing"); existing.setStoreNameSnapshot("Store"); existing.setGameNameSnapshot("Game"); existing.setQuantity(1); existing.setMultiple(2); existing.setUnitPrice(new BigDecimal("2.00")); existing.setTotalAmount(new BigDecimal("4.00")); existing.setOrderStatus(OrderStatus.CREATED); existing.setPaymentStatus(PaymentStatus.NOT_REQUIRED); when(idempotency.claim(userId, "key-1234", "hash")).thenReturn(new IdempotencyService.IdempotencyClaim(false, resourceId)); when(orders.findByIdAndUserId(resourceId, userId)).thenReturn(Optional.of(existing)); assertThat(service.create(new CreateOrderRequest(storeId, gameId, new SelectionPreviewRequest(List.of(), 2)), "key-1234").orderNo()).isEqualTo("DM-existing"); verify(orders, never()).save(any()); }
    @Test void sameKeyDifferentHashIsRejected() { when(idempotency.claim(userId, "key-1234", "hash")).thenThrow(new com.lottery.admin.common.exception.BusinessException(com.lottery.admin.common.exception.ErrorCode.IDEMPOTENCY_CONFLICT, "conflict")); assertThatThrownBy(() -> service.create(new CreateOrderRequest(storeId, gameId, new SelectionPreviewRequest(List.of(), 2)), "key-1234")).isInstanceOfSatisfying(com.lottery.admin.common.exception.BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(com.lottery.admin.common.exception.ErrorCode.IDEMPOTENCY_CONFLICT)); }
    @Test void cancelCreatedOrderIsIdempotent() { OrderEntity order = new OrderEntity(); order.setOrderStatus(OrderStatus.CREATED); order.setPaymentStatus(PaymentStatus.NOT_REQUIRED); order.setQuantity(1); order.setMultiple(2); order.setUnitPrice(new BigDecimal("2.00")); order.setTotalAmount(new BigDecimal("4.00")); when(orders.findByIdAndUserId(any(), eq(userId))).thenReturn(Optional.of(order)); when(orders.save(any())).thenAnswer(invocation -> invocation.getArgument(0)); assertThat(service.cancel(UUID.randomUUID(), new CancelOrderRequest("用户主动取消")).orderStatus()).isEqualTo(OrderStatus.CANCELLED); order.setOrderStatus(OrderStatus.CANCELLED); assertThat(service.cancel(UUID.randomUUID(), new CancelOrderRequest("再次取消")).orderStatus()).isEqualTo(OrderStatus.CANCELLED); }
    @Test void missingKeyIsRejected() { when(idempotency.requireValidKey(null)).thenThrow(new com.lottery.admin.common.exception.BusinessException(com.lottery.admin.common.exception.ErrorCode.IDEMPOTENCY_KEY_REQUIRED, "required")); assertThatThrownBy(() -> service.create(new CreateOrderRequest(storeId, gameId, new SelectionPreviewRequest(List.of(), 2)), null)).isInstanceOf(com.lottery.admin.common.exception.BusinessException.class); verifyNoInteractions(preview); }
    @Test void otherUsersOrderCannotBeCancelled() { when(orders.findByIdAndUserId(any(), eq(userId))).thenReturn(Optional.empty()); assertThatThrownBy(() -> service.cancel(UUID.randomUUID(), new CancelOrderRequest("reason"))).isInstanceOfSatisfying(com.lottery.admin.common.exception.BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(com.lottery.admin.common.exception.ErrorCode.ORDER_NOT_FOUND)); }
}
