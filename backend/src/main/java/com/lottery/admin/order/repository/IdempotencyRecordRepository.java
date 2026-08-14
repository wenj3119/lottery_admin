package com.lottery.admin.order.repository;

import com.lottery.admin.order.entity.IdempotencyRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecordEntity, UUID> {
    Optional<IdempotencyRecordEntity> findByUserIdAndIdempotencyKey(UUID userId, String key);
    void deleteByUserIdAndIdempotencyKey(UUID userId, String key);
}
