package com.lottery.admin.order.statemachine;

import com.lottery.admin.order.entity.OrderStatus;
import org.springframework.stereotype.Component;

@Component
public class OrderTransitionValidator {
    private final OrderStateMachine stateMachine;
    public OrderTransitionValidator(OrderStateMachine stateMachine) { this.stateMachine = stateMachine; }
    public OrderStatus validate(OrderStatus current, OrderOperation operation) { return stateMachine.transition(current, operation); }
}
