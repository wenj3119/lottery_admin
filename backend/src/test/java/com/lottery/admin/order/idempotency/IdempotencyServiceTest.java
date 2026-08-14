package com.lottery.admin.order.idempotency;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.order.entity.IdempotencyRecordEntity;
import com.lottery.admin.order.repository.IdempotencyRecordRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.util.Optional;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class IdempotencyServiceTest {
    @Test void missingOrUnsafeKeyIsRejected() { var service = new IdempotencyService(Mockito.mock(IdempotencyRecordRepository.class)); assertThatThrownBy(() -> service.requireValidKey(null)).isInstanceOfSatisfying(BusinessException.class, e -> org.assertj.core.api.Assertions.assertThat(e.getCode()).isEqualTo(ErrorCode.IDEMPOTENCY_KEY_REQUIRED)); assertThatThrownBy(() -> service.requireValidKey("short")).isInstanceOf(BusinessException.class); }
    @Test void existingDifferentHashIsConflict() { var repository = Mockito.mock(IdempotencyRecordRepository.class); var service = new IdempotencyService(repository); UUID user = UUID.randomUUID(); var record = new IdempotencyRecordEntity(); record.setRequestHash("old"); when(repository.findByUserIdAndIdempotencyKey(user, "key-1234")).thenReturn(Optional.of(record)); assertThatThrownBy(() -> service.claim(user, "key-1234", "new")).isInstanceOfSatisfying(BusinessException.class, e -> org.assertj.core.api.Assertions.assertThat(e.getCode()).isEqualTo(ErrorCode.IDEMPOTENCY_CONFLICT)); }
}
