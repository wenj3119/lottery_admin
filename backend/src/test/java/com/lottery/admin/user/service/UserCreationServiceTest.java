package com.lottery.admin.user.service;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.user.entity.UserEntity;
import com.lottery.admin.user.entity.UserRole;
import com.lottery.admin.user.entity.UserStatus;
import com.lottery.admin.user.repository.UserRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserCreationServiceTest {
    @Mock UserRepository users;
    @Mock PasswordEncoder encoder;

    @Test
    void createsActiveUserWithBcryptHashAndNormalizedIdentity() {
        when(users.existsByUsername("user01")).thenReturn(false);
        when(users.existsByPhone("13800000001")).thenReturn(false);
        when(encoder.encode("Password123!")).thenReturn("bcrypt-hash");
        when(users.saveAndFlush(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserEntity user = new UserCreationService(users, encoder)
                .create(" user01 ", " 13800000001 ", "Password123!", "Demo", UserRole.USER);

        assertThat(user.getUsername()).isEqualTo("user01");
        assertThat(user.getPhone()).isEqualTo("13800000001");
        assertThat(user.getPasswordHash()).isEqualTo("bcrypt-hash");
        assertThat(user.getRole()).isEqualTo(UserRole.USER);
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void rejectsDuplicateUsernameBeforeInsert() {
        when(users.existsByUsername("user01")).thenReturn(true);

        assertThatThrownBy(() -> new UserCreationService(users, encoder)
                .create("user01", "13800000001", "Password123!", null, UserRole.USER))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ErrorCode.USER_USERNAME_ALREADY_EXISTS));
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void rejectsDuplicatePhoneBeforeInsert() {
        when(users.existsByUsername("user01")).thenReturn(false);
        when(users.existsByPhone("13800000001")).thenReturn(true);

        assertThatThrownBy(() -> new UserCreationService(users, encoder)
                .create("user01", "13800000001", "Password123!", null, UserRole.USER))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ErrorCode.USER_PHONE_ALREADY_EXISTS));
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void mapsPhoneUniqueConstraintRaceToBusinessConflict() {
        when(users.existsByUsername("user01")).thenReturn(false);
        when(users.existsByPhone("13800000001")).thenReturn(false);
        when(encoder.encode("Password123!")).thenReturn("bcrypt-hash");
        ConstraintViolationException violation = new ConstraintViolationException("duplicate", null, "uk_users_phone");
        when(users.saveAndFlush(any(UserEntity.class))).thenThrow(new DataIntegrityViolationException("duplicate", violation));

        assertThatThrownBy(() -> new UserCreationService(users, encoder)
                .create("user01", "13800000001", "Password123!", null, UserRole.USER))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ErrorCode.USER_PHONE_ALREADY_EXISTS));
    }
}
