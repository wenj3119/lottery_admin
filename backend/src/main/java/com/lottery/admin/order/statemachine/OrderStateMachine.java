package com.lottery.admin.order.statemachine;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.order.entity.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderStateMachine {
    private final Map<Key, OrderStatus> transitions = Map.ofEntries(
        entry(OrderStatus.CREATED, OrderOperation.STAFF_ACCEPT, OrderStatus.ACCEPTED),
        entry(OrderStatus.CREATED, OrderOperation.STAFF_REJECT, OrderStatus.REJECTED),
        entry(OrderStatus.CREATED, OrderOperation.USER_CANCEL, OrderStatus.CANCELLED),
        entry(OrderStatus.ACCEPTED, OrderOperation.ENTER_MOCK_PAYMENT_PENDING, OrderStatus.MOCK_PAYMENT_PENDING),
        entry(OrderStatus.ACCEPTED, OrderOperation.STAFF_REJECT, OrderStatus.REJECTED),
        entry(OrderStatus.ACCEPTED, OrderOperation.USER_CANCEL, OrderStatus.CANCELLED),
        entry(OrderStatus.MOCK_PAYMENT_PENDING, OrderOperation.USER_SUBMIT_MOCK_PAYMENT, OrderStatus.MOCK_PAYMENT_SUBMITTED),
        entry(OrderStatus.MOCK_PAYMENT_PENDING, OrderOperation.USER_CANCEL, OrderStatus.CANCELLED),
        entry(OrderStatus.MOCK_PAYMENT_PENDING, OrderOperation.STAFF_REJECT, OrderStatus.REJECTED),
        entry(OrderStatus.MOCK_PAYMENT_SUBMITTED, OrderOperation.STAFF_CONFIRM_MOCK_PAYMENT, OrderStatus.MOCK_PAYMENT_CONFIRMED),
        entry(OrderStatus.MOCK_PAYMENT_SUBMITTED, OrderOperation.STAFF_REJECT, OrderStatus.REJECTED),
        entry(OrderStatus.MOCK_PAYMENT_CONFIRMED, OrderOperation.STAFF_START_PROCESSING, OrderStatus.PROCESSING),
        entry(OrderStatus.PROCESSING, OrderOperation.STAFF_UPLOAD_VOUCHER, OrderStatus.VOUCHER_UPLOADED),
        entry(OrderStatus.VOUCHER_UPLOADED, OrderOperation.STAFF_WAIT_OFFLINE_CONFIRMATION, OrderStatus.OFFLINE_CONFIRMATION_PENDING),
        entry(OrderStatus.OFFLINE_CONFIRMATION_PENDING, OrderOperation.STAFF_COMPLETE, OrderStatus.COMPLETED)
    );

    public OrderStatus transition(OrderStatus current, OrderOperation operation) {
        OrderStatus next = transitions.get(new Key(current, operation));
        if (next == null) throw new BusinessException(ErrorCode.ORDER_STATUS_CONFLICT, "当前订单状态不允许执行该操作");
        return next;
    }

    private static Map.Entry<Key, OrderStatus> entry(OrderStatus status, OrderOperation operation, OrderStatus next) {
        return Map.entry(new Key(status, operation), next);
    }
    private record Key(OrderStatus status, OrderOperation operation) { }
}
