package com.lottery.admin.auth.token;

import com.lottery.admin.auth.entity.RefreshTokenEntity;
import com.lottery.admin.auth.repository.RefreshTokenRepository;
import com.lottery.admin.common.exception.*;
import com.lottery.admin.security.jwt.JwtProperties;
import com.lottery.admin.user.entity.*;
import com.lottery.admin.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class RefreshTokenServiceTest {
    @Mock RefreshTokenRepository repository; @Mock UserRepository users;
    @Test void revokedRotatedTokenCannotBeUsedAgain() {
        JwtProperties props = new JwtProperties(); props.setRefreshTokenTtl(java.time.Duration.ofDays(7)); RefreshTokenService service = new RefreshTokenService(repository, users, props);
        RefreshTokenEntity old = new RefreshTokenEntity(); old.setUserId(UUID.randomUUID()); old.setTokenHash(RefreshTokenService.hash("token")); old.setExpiresAt(Instant.now().plusSeconds(60)); old.setRevokedAt(Instant.now()); old.setReplacedByTokenId(UUID.randomUUID()); when(repository.findByTokenHashForUpdate(anyString())).thenReturn(Optional.of(old));
        assertThatThrownBy(() -> service.rotate("token")).isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(ErrorCode.AUTH_REFRESH_TOKEN_REUSED));
        verifyNoInteractions(users);
    }
    @Test void expiredTokenCannotBeUsed() {
        JwtProperties props = new JwtProperties(); props.setRefreshTokenTtl(java.time.Duration.ofDays(7)); RefreshTokenService service = new RefreshTokenService(repository, users, props);
        RefreshTokenEntity old = new RefreshTokenEntity(); old.setUserId(UUID.randomUUID()); old.setTokenHash(RefreshTokenService.hash("token")); old.setExpiresAt(Instant.now().minusSeconds(1)); when(repository.findByTokenHashForUpdate(anyString())).thenReturn(Optional.of(old));
        assertThatThrownBy(() -> service.rotate("token")).isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(ErrorCode.AUTH_REFRESH_TOKEN_EXPIRED));
    }
}
