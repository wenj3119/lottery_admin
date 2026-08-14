package com.lottery.admin.order.mapper;

import com.lottery.admin.order.dto.*;
import com.lottery.admin.order.entity.*;
import com.lottery.admin.selection.dto.SelectionPreviewResult;
import java.util.List;

public class OrderMapper {
    private OrderMapper() { }
    public static OrderEntity fromPreview(java.util.UUID userId, String orderNo, SelectionPreviewResult result) {
        OrderEntity order = new OrderEntity(); order.setUserId(userId); order.setOrderNo(orderNo); order.setStoreId(result.storeId()); order.setGameId(result.gameId()); order.setStoreNameSnapshot(result.storeName()); order.setGameNameSnapshot(result.gameName()); order.setGameRuleSnapshot(result.gameRule()); order.setSelectionSnapshot(toSnapshot(result)); order.setQuantity(result.quantity()); order.setMultiple(result.multiple()); order.setUnitPrice(result.unitPrice()); order.setTotalAmount(result.totalAmount()); order.setOrderStatus(OrderStatus.CREATED); order.setPaymentStatus(PaymentStatus.NOT_REQUIRED); return order;
    }
    public static OrderSelectionSnapshot toSnapshot(SelectionPreviewResult result) { return new OrderSelectionSnapshot(result.selection().sets().stream().map(set -> new OrderSelectionSetSnapshot(set.groups().stream().map(group -> new OrderSelectionGroupSnapshot(group.code(), List.copyOf(group.numbers()))).toList())).toList()); }
    public static OrderResponse response(OrderEntity order) { return new OrderResponse(order.getId(), order.getOrderNo(), order.getStoreId(), order.getStoreNameSnapshot(), order.getGameId(), order.getGameNameSnapshot(), order.getSelectionSnapshot(), order.getQuantity(), order.getMultiple(), order.getUnitPrice(), order.getTotalAmount(), order.getOrderStatus(), order.getPaymentStatus(), order.getCancelReason(), order.getCancelledAt(), order.getCreatedAt(), order.getUpdatedAt()); }
    public static OrderListItemResponse listItem(OrderEntity order) { return new OrderListItemResponse(order.getId(), order.getOrderNo(), order.getUserId(), order.getStoreNameSnapshot(), order.getGameNameSnapshot(), order.getQuantity(), order.getMultiple(), order.getTotalAmount(), order.getOrderStatus(), order.getPaymentStatus(), order.getCreatedAt(), order.getUpdatedAt()); }
    public static OrderDetailResponse detail(OrderEntity order) { return new OrderDetailResponse(order.getId(), order.getOrderNo(), order.getUserId(), order.getStoreId(), order.getStoreNameSnapshot(), order.getGameId(), order.getGameNameSnapshot(), order.getGameRuleSnapshot(), order.getSelectionSnapshot(), order.getQuantity(), order.getMultiple(), order.getUnitPrice(), order.getTotalAmount(), order.getOrderStatus(), order.getPaymentStatus(), order.getCancelReason(), order.getCancelledAt(), order.getAcceptedBy(), order.getAcceptedAt(), order.getRejectReason(), order.getRejectedAt(), order.getMockPaymentPendingAt(), order.getMockPaymentSubmittedAt(), order.getMockPaymentConfirmedAt(), order.getMockPaymentConfirmedBy(), order.getProcessingStartedAt(), order.getProcessingStartedBy(), order.getVoucherUploadedAt(), order.getVoucherUploadedBy(), order.getOfflineConfirmationPendingAt(), order.getOfflineConfirmationSetBy(), order.getCompletedAt(), order.getCompletedBy(), order.getCreatedAt(), order.getUpdatedAt()); }
}
