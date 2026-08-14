package com.lottery.admin.auth.service;

import com.lottery.admin.auth.dto.LoginRequest;
import com.lottery.admin.auth.token.RefreshTokenService;
import com.lottery.admin.common.exception.*;
import com.lottery.admin.security.jwt.*;
import com.lottery.admin.security.rate.LoginRateLimiter;
import com.lottery.admin.user.entity.*;
import com.lottery.admin.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository users; @Mock PasswordEncoder encoder; @Mock JwtTokenProvider jwt; @Mock RefreshTokenService refreshTokens; @Mock LoginRateLimiter limiter; @Mock com.lottery.admin.user.service.UserService userService;
    @Test void successfulLoginIssuesBothTokens() {
        JwtProperties props = new JwtProperties(); props.setAccessTokenTtl(java.time.Duration.ofMinutes(15)); UserEntity user = user();
        when(limiter.isBlocked("user01", "127.0.0.1")).thenReturn(false); when(users.findByUsername("user01")).thenReturn(Optional.of(user)); when(encoder.matches("Password123!", "hash")).thenReturn(true); when(jwt.createAccessToken(user)).thenReturn("access"); RefreshTokenService.IssuedToken issued = new RefreshTokenService.IssuedToken("refresh", new com.lottery.admin.auth.entity.RefreshTokenEntity()); when(refreshTokens.issue(user)).thenReturn(issued);
        AuthService service = new AuthService(users, userService, encoder, jwt, props, refreshTokens, limiter); var response = service.login(new LoginRequest("user01", "Password123!"), "127.0.0.1");
        assertThat(response.accessToken()).isEqualTo("access"); assertThat(response.refreshToken()).isEqualTo("refresh"); verify(limiter).recordSuccess("user01", "127.0.0.1");
    }
    @Test void wrongPasswordDoesNotRevealUserExistence() {
        UserEntity user = user(); when(limiter.isBlocked(anyString(), anyString())).thenReturn(false); when(users.findByUsername("user01")).thenReturn(Optional.of(user)); when(encoder.matches(anyString(), anyString())).thenReturn(false); AuthService service = new AuthService(users, userService, encoder, jwt, new JwtProperties(), refreshTokens, limiter);
        assertThatThrownBy(() -> service.login(new LoginRequest("user01", "bad"), "127.0.0.1")).isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(ErrorCode.AUTH_INVALID_CREDENTIALS));
    }
    private UserEntity user() { UserEntity user = new UserEntity(); org.springframework.test.util.ReflectionTestUtils.setField(user, "id", UUID.randomUUID()); user.setUsername("user01"); user.setPhone("13800000001"); user.setPasswordHash("hash"); user.setRole(UserRole.USER); user.setStatus(UserStatus.ACTIVE); user.setTokenVersion(0); return user; }
}
