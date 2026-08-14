package com.lottery.admin.order.operation;

import com.lottery.admin.order.entity.OrderEntity;
import com.lottery.admin.order.statemachine.OrderOperation;
import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.common.web.RequestMetadataProvider;
import com.lottery.admin.security.context.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderOperationLogService {
    private final OrderOperationLogRepository repository; private final UserContext userContext; private final RequestMetadataProvider metadata;
    public OrderOperationLogService(OrderOperationLogRepository repository, UserContext userContext, RequestMetadataProvider metadata) { this.repository = repository; this.userContext = userContext; this.metadata = metadata; }
    public void append(OrderEntity order, UUID operatorId, OrderOperation operation, OrderStatus before, OrderStatus after, Map<String, Object> data) {
        OrderOperationLogEntity log = new OrderOperationLogEntity(); log.setOrderId(order.getId()); log.setOperatorId(operatorId); log.setOperatorRole(userContext.requireRole().name()); log.setOperationType(operation); log.setBeforeStatus(before); log.setAfterStatus(after); log.setOperationData(data); log.setIpAddress(metadata.ipAddress()); log.setUserAgent(metadata.userAgent()); repository.save(log);
    }
    @Transactional(readOnly = true) public List<OrderOperationLogResponse> list(UUID orderId) { return repository.findByOrderIdOrderByCreatedAtAsc(orderId).stream().map(x -> new OrderOperationLogResponse(x.getId(), x.getOrderId(), x.getOperatorId(), x.getOperatorRole(), x.getOperationType(), x.getBeforeStatus(), x.getAfterStatus(), x.getOperationData(), x.getCreatedAt())).toList(); }
}
