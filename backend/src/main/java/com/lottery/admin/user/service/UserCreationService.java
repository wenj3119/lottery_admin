package com.lottery.admin.user.service;

import com.lottery.admin.auth.dto.RegisterRequest;
import com.lottery.admin.common.exception.*;
import com.lottery.admin.user.entity.*;
import com.lottery.admin.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserCreationService {
    private final UserRepository users; private final PasswordEncoder encoder;
    public UserCreationService(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }
    @Transactional public UserEntity create(String username, String phone, String password, String nickname, UserRole role) {
        String normalizedUsername = username.trim();
        String normalizedPhone = phone.trim();
        if (users.existsByUsername(normalizedUsername)) throw duplicateUsername();
        if (users.existsByPhone(normalizedPhone)) throw duplicatePhone();
        UserEntity user = new UserEntity(); user.setUsername(normalizedUsername); user.setPhone(normalizedPhone); user.setPasswordHash(encoder.encode(password)); user.setNickname(nickname); user.setRole(role); user.setStatus(UserStatus.ACTIVE); user.setTokenVersion(0);
        try {
            return users.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            String constraint = constraintName(exception);
            if ("uk_users_username".equals(constraint)) throw duplicateUsername();
            if ("uk_users_phone".equals(constraint)) throw duplicatePhone();
            throw exception;
        }
    }
    public UserEntity create(RegisterRequest request) { return create(request.username(), request.phone(), request.password(), request.nickname(), UserRole.USER); }
    private BusinessException duplicateUsername() { return new BusinessException(ErrorCode.USER_USERNAME_ALREADY_EXISTS, "用户名已存在", HttpStatus.CONFLICT); }
    private BusinessException duplicatePhone() { return new BusinessException(ErrorCode.USER_PHONE_ALREADY_EXISTS, "手机号已被使用", HttpStatus.CONFLICT); }
    private String constraintName(Throwable throwable) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (current instanceof org.hibernate.exception.ConstraintViolationException violation) return violation.getConstraintName();
        }
        return null;
    }
}
