package com.lottery.admin.order.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "idempotency_records", uniqueConstraints = @UniqueConstraint(name = "uk_idempotency_user_key", columnNames = {"user_id", "idempotency_key"}))
public class IdempotencyRecordEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(name = "idempotency_key", nullable = false, length = 128) private String idempotencyKey;
    @Column(name = "request_hash", nullable = false, length = 64) private String requestHash;
    @Column(name = "resource_type", nullable = false, length = 40) private String resourceType;
    @Column(name = "resource_id") private UUID resourceId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "expires_at") private Instant expiresAt;
    @PrePersist void create() { if (createdAt == null) createdAt = Instant.now(); }
    public UUID getId() { return id; } public UUID getUserId() { return userId; } public void setUserId(UUID v) { userId = v; } public String getIdempotencyKey() { return idempotencyKey; } public void setIdempotencyKey(String v) { idempotencyKey = v; } public String getRequestHash() { return requestHash; } public void setRequestHash(String v) { requestHash = v; } public String getResourceType() { return resourceType; } public void setResourceType(String v) { resourceType = v; } public UUID getResourceId() { return resourceId; } public void setResourceId(UUID v) { resourceId = v; } public Instant getCreatedAt() { return createdAt; } public Instant getExpiresAt() { return expiresAt; } public void setExpiresAt(Instant v) { expiresAt = v; }
}
