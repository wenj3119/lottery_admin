package com.lottery.admin.order.entity;

import com.lottery.admin.game.dto.GameRuleConfig;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders", uniqueConstraints = @UniqueConstraint(name = "uk_orders_order_no", columnNames = "order_no"))
public class OrderEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "order_no", nullable = false, length = 24) private String orderNo;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(name = "store_id", nullable = false) private UUID storeId;
    @Column(name = "game_id", nullable = false) private UUID gameId;
    @Column(name = "store_name_snapshot", nullable = false, length = 120) private String storeNameSnapshot;
    @Column(name = "game_name_snapshot", nullable = false, length = 120) private String gameNameSnapshot;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "game_rule_snapshot", nullable = false, columnDefinition = "jsonb") private GameRuleConfig gameRuleSnapshot;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "selection_snapshot", nullable = false, columnDefinition = "jsonb") private OrderSelectionSnapshot selectionSnapshot;
    @Column(nullable = false) private Integer quantity;
    @Column(nullable = false) private Integer multiple;
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2) private BigDecimal unitPrice;
    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2) private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING) @Column(name = "payment_status", nullable = false, length = 40) private PaymentStatus paymentStatus;
    @Enumerated(EnumType.STRING) @Column(name = "order_status", nullable = false, length = 40) private OrderStatus orderStatus;
    @Column(name = "cancel_reason", length = 200) private String cancelReason;
    @Column(name = "cancelled_at") private Instant cancelledAt;
    @Column(name = "accepted_by") private UUID acceptedBy;
    @Column(name = "accepted_at") private Instant acceptedAt;
    @Column(name = "reject_reason", length = 200) private String rejectReason;
    @Column(name = "rejected_at") private Instant rejectedAt;
    @Column(name = "mock_payment_pending_at") private Instant mockPaymentPendingAt;
    @Column(name = "mock_payment_submitted_at") private Instant mockPaymentSubmittedAt;
    @Column(name = "mock_payment_confirmed_at") private Instant mockPaymentConfirmedAt;
    @Column(name = "mock_payment_confirmed_by") private UUID mockPaymentConfirmedBy;
    @Column(name = "processing_started_at") private Instant processingStartedAt;
    @Column(name = "processing_started_by") private UUID processingStartedBy;
    @Column(name = "voucher_uploaded_at") private Instant voucherUploadedAt;
    @Column(name = "voucher_uploaded_by") private UUID voucherUploadedBy;
    @Column(name = "offline_confirmation_pending_at") private Instant offlineConfirmationPendingAt;
    @Column(name = "offline_confirmation_set_by") private UUID offlineConfirmationSetBy;
    @Column(name = "completed_at") private Instant completedAt;
    @Column(name = "completed_by") private UUID completedBy;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Version @Column(nullable = false) private Long version;

    @PrePersist void create() { if (createdAt == null) createdAt = Instant.now(); if (updatedAt == null) updatedAt = createdAt; if (version == null) version = 0L; }
    @PreUpdate void update() { updatedAt = Instant.now(); }
    public UUID getId() { return id; } public String getOrderNo() { return orderNo; } public void setOrderNo(String v) { orderNo = v; }
    public UUID getUserId() { return userId; } public void setUserId(UUID v) { userId = v; } public UUID getStoreId() { return storeId; } public void setStoreId(UUID v) { storeId = v; } public UUID getGameId() { return gameId; } public void setGameId(UUID v) { gameId = v; }
    public String getStoreNameSnapshot() { return storeNameSnapshot; } public void setStoreNameSnapshot(String v) { storeNameSnapshot = v; } public String getGameNameSnapshot() { return gameNameSnapshot; } public void setGameNameSnapshot(String v) { gameNameSnapshot = v; }
    public GameRuleConfig getGameRuleSnapshot() { return gameRuleSnapshot; } public void setGameRuleSnapshot(GameRuleConfig v) { gameRuleSnapshot = v; } public OrderSelectionSnapshot getSelectionSnapshot() { return selectionSnapshot; } public void setSelectionSnapshot(OrderSelectionSnapshot v) { selectionSnapshot = v; }
    public Integer getQuantity() { return quantity; } public void setQuantity(Integer v) { quantity = v; } public Integer getMultiple() { return multiple; } public void setMultiple(Integer v) { multiple = v; } public BigDecimal getUnitPrice() { return unitPrice; } public void setUnitPrice(BigDecimal v) { unitPrice = v; } public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal v) { totalAmount = v; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; } public void setPaymentStatus(PaymentStatus v) { paymentStatus = v; } public OrderStatus getOrderStatus() { return orderStatus; } public void setOrderStatus(OrderStatus v) { orderStatus = v; }
    public String getCancelReason() { return cancelReason; } public void setCancelReason(String v) { cancelReason = v; } public Instant getCancelledAt() { return cancelledAt; } public void setCancelledAt(Instant v) { cancelledAt = v; } public Instant getCreatedAt() { return createdAt; } public Instant getUpdatedAt() { return updatedAt; } public Long getVersion() { return version; }
    public UUID getAcceptedBy() { return acceptedBy; } public void setAcceptedBy(UUID v) { acceptedBy = v; } public Instant getAcceptedAt() { return acceptedAt; } public void setAcceptedAt(Instant v) { acceptedAt = v; }
    public String getRejectReason() { return rejectReason; } public void setRejectReason(String v) { rejectReason = v; } public Instant getRejectedAt() { return rejectedAt; }
    public void setRejectedAt(Instant v) { rejectedAt = v; } public Instant getMockPaymentPendingAt() { return mockPaymentPendingAt; } public void setMockPaymentPendingAt(Instant v) { mockPaymentPendingAt = v; }
    public Instant getMockPaymentSubmittedAt() { return mockPaymentSubmittedAt; } public void setMockPaymentSubmittedAt(Instant v) { mockPaymentSubmittedAt = v; } public Instant getMockPaymentConfirmedAt() { return mockPaymentConfirmedAt; } public void setMockPaymentConfirmedAt(Instant v) { mockPaymentConfirmedAt = v; }
    public UUID getMockPaymentConfirmedBy() { return mockPaymentConfirmedBy; } public void setMockPaymentConfirmedBy(UUID v) { mockPaymentConfirmedBy = v; } public Instant getProcessingStartedAt() { return processingStartedAt; } public void setProcessingStartedAt(Instant v) { processingStartedAt = v; }
    public UUID getProcessingStartedBy() { return processingStartedBy; } public void setProcessingStartedBy(UUID v) { processingStartedBy = v; }
    public Instant getVoucherUploadedAt() { return voucherUploadedAt; } public void setVoucherUploadedAt(Instant v) { voucherUploadedAt = v; }
    public UUID getVoucherUploadedBy() { return voucherUploadedBy; } public void setVoucherUploadedBy(UUID v) { voucherUploadedBy = v; }
    public Instant getOfflineConfirmationPendingAt() { return offlineConfirmationPendingAt; } public void setOfflineConfirmationPendingAt(Instant v) { offlineConfirmationPendingAt = v; }
    public UUID getOfflineConfirmationSetBy() { return offlineConfirmationSetBy; } public void setOfflineConfirmationSetBy(UUID v) { offlineConfirmationSetBy = v; }
    public Instant getCompletedAt() { return completedAt; } public void setCompletedAt(Instant v) { completedAt = v; }
    public UUID getCompletedBy() { return completedBy; } public void setCompletedBy(UUID v) { completedBy = v; }
}
