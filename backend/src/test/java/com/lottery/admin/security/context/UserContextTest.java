package com.lottery.admin.security.context;

import com.lottery.admin.user.entity.UserRole;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

class UserContextTest {
    @AfterEach void clear() { SecurityContextHolder.clearContext(); }
    @Test void readsCurrentUserFromSecurityContext() { CurrentUser expected = new CurrentUser(UUID.randomUUID(), "user01", UserRole.USER); SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(expected, null)); UserContext context = new UserContext(); assertThat(context.requireCurrentUser()).isEqualTo(expected); assertThat(context.requireUserId()).isEqualTo(expected.userId()); assertThat(context.requireRole()).isEqualTo(UserRole.USER); }
}
