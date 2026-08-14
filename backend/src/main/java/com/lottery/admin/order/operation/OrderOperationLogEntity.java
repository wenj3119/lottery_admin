package com.lottery.admin.order.operation;

import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.statemachine.OrderOperation;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "order_operation_logs")
public class OrderOperationLogEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "order_id", nullable = false) private UUID orderId;
    @Column(name = "operator_id", nullable = false) private UUID operatorId;
    @Column(name = "operator_role", nullable = false, length = 40) private String operatorRole;
    @Enumerated(EnumType.STRING) @Column(name = "operation_type", nullable = false, length = 60) private OrderOperation operationType;
    @Enumerated(EnumType.STRING) @Column(name = "before_status", nullable = false, length = 40) private OrderStatus beforeStatus;
    @Enumerated(EnumType.STRING) @Column(name = "after_status", nullable = false, length = 40) private OrderStatus afterStatus;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "operation_data", columnDefinition = "jsonb") private Map<String, Object> operationData;
    @Column(name = "ip_address", length = 80) private String ipAddress;
    @Column(name = "user_agent", length = 500) private String userAgent;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @PrePersist void create() { if (createdAt == null) createdAt = Instant.now(); }
    public UUID getId() { return id; } public UUID getOrderId() { return orderId; } public void setOrderId(UUID v) { orderId = v; }
    public UUID getOperatorId() { return operatorId; } public void setOperatorId(UUID v) { operatorId = v; } public String getOperatorRole() { return operatorRole; } public void setOperatorRole(String v) { operatorRole = v; }
    public OrderOperation getOperationType() { return operationType; } public void setOperationType(OrderOperation v) { operationType = v; } public OrderStatus getBeforeStatus() { return beforeStatus; } public void setBeforeStatus(OrderStatus v) { beforeStatus = v; }
    public OrderStatus getAfterStatus() { return afterStatus; } public void setAfterStatus(OrderStatus v) { afterStatus = v; } public Map<String, Object> getOperationData() { return operationData; } public void setOperationData(Map<String, Object> v) { operationData = v; }
    public String getIpAddress() { return ipAddress; } public void setIpAddress(String v) { ipAddress = v; } public String getUserAgent() { return userAgent; } public void setUserAgent(String v) { userAgent = v; } public Instant getCreatedAt() { return createdAt; }
}
