package com.lottery.admin.order.service;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.order.entity.OrderEntity;
import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.entity.PaymentStatus;
import com.lottery.admin.order.operation.OrderOperationLogService;
import com.lottery.admin.order.statemachine.OrderOperation;
import com.lottery.admin.order.statemachine.OrderStateMachine;
import com.lottery.admin.security.context.UserContext;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderOperationService {
    private final OrderStateMachine stateMachine; private final OrderOperationLogService logs; private final UserContext userContext;
    public OrderOperationService(OrderStateMachine stateMachine, OrderOperationLogService logs, UserContext userContext) { this.stateMachine = stateMachine; this.logs = logs; this.userContext = userContext; }
    public OrderStatus transition(OrderEntity order, OrderOperation operation, Map<String, Object> data) {
        OrderStatus before = order.getOrderStatus(); OrderStatus after = stateMachine.transition(before, operation); UUID actor = userContext.requireUserId(); Instant now = Instant.now();
        apply(order, operation, after, actor, now, data); logs.append(order, actor, operation, before, after, data); return after;
    }
    private void apply(OrderEntity o, OrderOperation op, OrderStatus after, UUID actor, Instant now, Map<String, Object> data) {
        o.setOrderStatus(after);
        switch (op) {
            case STAFF_ACCEPT -> { o.setAcceptedBy(actor); o.setAcceptedAt(now); }
            case STAFF_REJECT -> { o.setRejectReason(String.valueOf(data.get("reason"))); o.setRejectedAt(now); }
            case ENTER_MOCK_PAYMENT_PENDING -> { o.setPaymentStatus(PaymentStatus.MOCK_PAYMENT_PENDING); o.setMockPaymentPendingAt(now); }
            case USER_SUBMIT_MOCK_PAYMENT -> { o.setPaymentStatus(PaymentStatus.MOCK_PAYMENT_SUBMITTED); o.setMockPaymentSubmittedAt(now); }
            case STAFF_CONFIRM_MOCK_PAYMENT -> { o.setPaymentStatus(PaymentStatus.MOCK_PAYMENT_CONFIRMED); o.setMockPaymentConfirmedAt(now); o.setMockPaymentConfirmedBy(actor); }
            case STAFF_START_PROCESSING -> { o.setProcessingStartedAt(now); o.setProcessingStartedBy(actor); }
            case STAFF_UPLOAD_VOUCHER -> { o.setVoucherUploadedAt(now); o.setVoucherUploadedBy(actor); }
            case STAFF_WAIT_OFFLINE_CONFIRMATION -> { o.setOfflineConfirmationPendingAt(now); o.setOfflineConfirmationSetBy(actor); }
            case STAFF_COMPLETE -> { o.setCompletedAt(now); o.setCompletedBy(actor); }
            case USER_CANCEL -> { o.setCancelReason(data == null ? null : (String) data.get("reason")); o.setCancelledAt(now); }
        }
    }
    public static BusinessException optimisticLock() { return new BusinessException(ErrorCode.ORDER_VERSION_CONFLICT, "订单已被其他操作更新，请刷新后重试"); }
}
