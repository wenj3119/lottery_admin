package com.lottery.admin.order.idempotency;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.order.entity.IdempotencyRecordEntity;
import com.lottery.admin.order.repository.IdempotencyRecordRepository;
import com.lottery.admin.selection.dto.SelectionPreviewResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class IdempotencyService {
    private final IdempotencyRecordRepository repository;
    public IdempotencyService(IdempotencyRecordRepository repository) { this.repository = repository; }
    public String requireValidKey(String key) { if (key == null || key.length() < 8 || key.length() > 128 || !key.matches("[A-Za-z0-9_-]+")) throw new BusinessException(ErrorCode.IDEMPOTENCY_KEY_REQUIRED, "Idempotency-Key 必须为 8 到 128 位安全字符串"); return key; }
    public String requestHash(SelectionPreviewResult result) { StringBuilder canonical = new StringBuilder().append(result.storeId()).append('|').append(result.gameId()).append('|').append(result.multiple()).append('|'); result.selection().sets().forEach(set -> { canonical.append('['); set.groups().forEach(group -> canonical.append(group.code()).append(':').append(group.numbers()).append(';')); canonical.append(']'); }); try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.toString().getBytes(StandardCharsets.UTF_8))); } catch (Exception e) { throw new IllegalStateException("无法计算请求摘要", e); } }
    public IdempotencyRecordEntity newRecord(UUID userId, String key, String hash, UUID resourceId) { IdempotencyRecordEntity record = new IdempotencyRecordEntity(); record.setUserId(userId); record.setIdempotencyKey(key); record.setRequestHash(hash); record.setResourceType("ORDER"); record.setResourceId(resourceId); record.setExpiresAt(Instant.now().plus(24, ChronoUnit.HOURS)); return record; }
    public java.util.Optional<IdempotencyRecordEntity> find(UUID userId, String key) { return repository.findByUserIdAndIdempotencyKey(userId, key); }
    public IdempotencyRecordEntity save(IdempotencyRecordEntity record) { return repository.save(record); }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public IdempotencyClaim claim(UUID userId, String key, String hash) {
        var existing = find(userId, key);
        if (existing.isPresent()) return existing.get().getRequestHash().equals(hash) ? new IdempotencyClaim(false, existing.get().getResourceId()) : conflict();
        IdempotencyRecordEntity record = newRecord(userId, key, hash, null);
        repository.saveAndFlush(record);
        return new IdempotencyClaim(true, null);
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(UUID userId, String key, UUID resourceId) { find(userId, key).ifPresent(record -> { record.setResourceId(resourceId); repository.save(record); }); }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void release(UUID userId, String key) { repository.deleteByUserIdAndIdempotencyKey(userId, key); }
    private IdempotencyClaim conflict() { throw new BusinessException(ErrorCode.IDEMPOTENCY_CONFLICT, "Idempotency-Key 已用于其他请求"); }
    public record IdempotencyClaim(boolean owner, UUID resourceId) { }
}
