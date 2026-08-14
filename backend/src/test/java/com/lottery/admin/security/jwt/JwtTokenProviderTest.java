package com.lottery.admin.security.jwt;

import com.lottery.admin.common.exception.*;
import com.lottery.admin.user.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

class JwtTokenProviderTest {
    private JwtTokenProvider provider() { JwtProperties props = new JwtProperties(); props.setSecret("test-secret-for-jwt-signing-must-be-at-least-32-bytes"); JwtTokenProvider provider = new JwtTokenProvider(props); ReflectionTestUtils.invokeMethod(provider, "validateSecret"); return provider; }
    @Test void createsAndParsesAccessToken() { UserEntity user = new UserEntity(); ReflectionTestUtils.setField(user, "id", UUID.randomUUID()); user.setUsername("user01"); user.setPhone("13800000001"); user.setRole(UserRole.USER); user.setTokenVersion(0); JwtTokenProvider provider = provider(); String token = provider.createAccessToken(user); assertThat(provider.parse(token).getSubject()).isEqualTo(user.getId().toString()); }
    @Test void rejectsTooShortSecret() { JwtProperties props = new JwtProperties(); props.setSecret("short"); JwtTokenProvider provider = new JwtTokenProvider(props); assertThatThrownBy(() -> ReflectionTestUtils.invokeMethod(provider, "validateSecret")).isInstanceOf(IllegalStateException.class); }
}
