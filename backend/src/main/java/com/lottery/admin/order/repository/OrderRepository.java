package com.lottery.admin.order.repository;

import com.lottery.admin.order.entity.OrderEntity;
import com.lottery.admin.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    Page<OrderEntity> findByUserId(UUID userId, Pageable pageable);
    Page<OrderEntity> findByUserIdAndOrderStatus(UUID userId, OrderStatus status, Pageable pageable);
    Optional<OrderEntity> findByIdAndUserId(UUID id, UUID userId);
    Optional<OrderEntity> findByIdAndStoreId(UUID id, UUID storeId);
    Page<OrderEntity> findByStoreId(UUID storeId, Pageable pageable);
    Page<OrderEntity> findByStoreIdAndOrderStatus(UUID storeId, OrderStatus status, Pageable pageable);
    Page<OrderEntity> findByStoreIdAndOrderStatusIn(UUID storeId, List<OrderStatus> statuses, Pageable pageable);
    @org.springframework.data.jpa.repository.Query("select o.orderStatus as orderStatus, count(o) as count from OrderEntity o where o.storeId = :storeId group by o.orderStatus")
    List<OrderStatusCount> countByStoreIdGroupByOrderStatus(@org.springframework.data.repository.query.Param("storeId") UUID storeId);
}
