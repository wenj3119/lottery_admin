package com.lottery.admin.user.service;

import com.lottery.admin.auth.dto.RegisterRequest;
import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.security.context.UserContext;
import com.lottery.admin.user.entity.*;
import com.lottery.admin.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository repository; @Mock PasswordEncoder encoder; @Mock UserContext context; @InjectMocks UserService service;
    @Test void registerAlwaysCreatesUserRoleAndActiveStatus() {
        when(repository.existsByUsername("user01")).thenReturn(false); when(repository.existsByPhone("13800000001")).thenReturn(false); when(encoder.encode("Password123!")).thenReturn("bcrypt"); when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        UserEntity user = service.register(new RegisterRequest("user01", "13800000001", "Password123!", "User 01"));
        assertThat(user.getRole()).isEqualTo(UserRole.USER); assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE); assertThat(user.getPasswordHash()).isEqualTo("bcrypt"); verify(repository).save(user);
    }
    @Test void duplicateUsernameUsesStableBusinessCode() {
        when(repository.existsByUsername("user01")).thenReturn(true);
        assertThatThrownBy(() -> service.register(new RegisterRequest("user01", "13800000001", "Password123!", null))).isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(ErrorCode.USER_USERNAME_ALREADY_EXISTS));
        verify(repository, never()).save(any());
    }
    @Test void duplicatePhoneUsesStableBusinessCode() {
        when(repository.existsByPhone("13800000001")).thenReturn(true);
        assertThatThrownBy(() -> service.register(new RegisterRequest("user01", "13800000001", "Password123!", null))).isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(ErrorCode.USER_PHONE_ALREADY_EXISTS));
    }
}
