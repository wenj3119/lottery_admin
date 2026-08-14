package com.lottery.admin.order.repository;

import com.lottery.admin.order.entity.OrderStatus;

public interface OrderStatusCount {
    OrderStatus getOrderStatus();
    long getCount();
}
