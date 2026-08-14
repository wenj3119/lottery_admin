package com.lottery.admin.order.statemachine;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.order.entity.OrderStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderStateMachineTest {
    private final OrderStateMachine machine = new OrderStateMachine();

    @Test void allowsThePhaseSevenHappyPath() {
        assertThat(machine.transition(OrderStatus.CREATED, OrderOperation.STAFF_ACCEPT)).isEqualTo(OrderStatus.ACCEPTED);
        assertThat(machine.transition(OrderStatus.ACCEPTED, OrderOperation.ENTER_MOCK_PAYMENT_PENDING)).isEqualTo(OrderStatus.MOCK_PAYMENT_PENDING);
        assertThat(machine.transition(OrderStatus.MOCK_PAYMENT_PENDING, OrderOperation.USER_SUBMIT_MOCK_PAYMENT)).isEqualTo(OrderStatus.MOCK_PAYMENT_SUBMITTED);
        assertThat(machine.transition(OrderStatus.MOCK_PAYMENT_SUBMITTED, OrderOperation.STAFF_CONFIRM_MOCK_PAYMENT)).isEqualTo(OrderStatus.MOCK_PAYMENT_CONFIRMED);
        assertThat(machine.transition(OrderStatus.MOCK_PAYMENT_CONFIRMED, OrderOperation.STAFF_START_PROCESSING)).isEqualTo(OrderStatus.PROCESSING);
    }

    @Test void allowsCancellationAndRejectionOnlyInDefinedStates() {
        assertThat(machine.transition(OrderStatus.CREATED, OrderOperation.USER_CANCEL)).isEqualTo(OrderStatus.CANCELLED);
        assertThat(machine.transition(OrderStatus.ACCEPTED, OrderOperation.USER_CANCEL)).isEqualTo(OrderStatus.CANCELLED);
        assertThat(machine.transition(OrderStatus.MOCK_PAYMENT_PENDING, OrderOperation.USER_CANCEL)).isEqualTo(OrderStatus.CANCELLED);
        assertThat(machine.transition(OrderStatus.CREATED, OrderOperation.STAFF_REJECT)).isEqualTo(OrderStatus.REJECTED);
        assertThat(machine.transition(OrderStatus.MOCK_PAYMENT_SUBMITTED, OrderOperation.STAFF_REJECT)).isEqualTo(OrderStatus.REJECTED);
    }

    @Test void rejectsIllegalTransitions() {
        assertThatThrownBy(() -> machine.transition(OrderStatus.CREATED, OrderOperation.STAFF_START_PROCESSING)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> machine.transition(OrderStatus.CANCELLED, OrderOperation.STAFF_ACCEPT)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> machine.transition(OrderStatus.MOCK_PAYMENT_SUBMITTED, OrderOperation.USER_CANCEL)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> machine.transition(OrderStatus.MOCK_PAYMENT_CONFIRMED, OrderOperation.STAFF_REJECT)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> machine.transition(OrderStatus.PROCESSING, OrderOperation.STAFF_COMPLETE)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> machine.transition(OrderStatus.VOUCHER_UPLOADED, OrderOperation.STAFF_COMPLETE)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> machine.transition(OrderStatus.COMPLETED, OrderOperation.STAFF_UPLOAD_VOUCHER)).isInstanceOf(BusinessException.class);
    }

    @Test void allowsVoucherCompletionPath() {
        assertThat(machine.transition(OrderStatus.PROCESSING, OrderOperation.STAFF_UPLOAD_VOUCHER)).isEqualTo(OrderStatus.VOUCHER_UPLOADED);
        assertThat(machine.transition(OrderStatus.VOUCHER_UPLOADED, OrderOperation.STAFF_WAIT_OFFLINE_CONFIRMATION)).isEqualTo(OrderStatus.OFFLINE_CONFIRMATION_PENDING);
        assertThat(machine.transition(OrderStatus.OFFLINE_CONFIRMATION_PENDING, OrderOperation.STAFF_COMPLETE)).isEqualTo(OrderStatus.COMPLETED);
    }
}
