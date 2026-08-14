package com.lottery.admin.order.operation;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface OrderOperationLogRepository extends JpaRepository<OrderOperationLogEntity, UUID> {
    List<OrderOperationLogEntity> findByOrderIdOrderByCreatedAtAsc(UUID orderId);
}
