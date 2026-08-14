package com.lottery.admin.user.service;

import com.lottery.admin.common.exception.*;
import com.lottery.admin.security.context.UserContext;
import com.lottery.admin.user.dto.*;
import com.lottery.admin.user.entity.*;
import com.lottery.admin.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository repository; private final UserContext userContext; private final UserCreationService creationService; private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository repository, PasswordEncoder passwordEncoder, UserContext userContext, UserCreationService creationService) { this.repository = repository; this.passwordEncoder = passwordEncoder; this.userContext = userContext; this.creationService = creationService; }
    @Transactional public UserEntity register(com.lottery.admin.auth.dto.RegisterRequest request) { if (creationService != null) return creationService.create(request); UserEntity user = new UserEntity(); if(repository.existsByUsername(request.username())) throw new BusinessException(ErrorCode.USER_USERNAME_ALREADY_EXISTS,"用户名已存在",HttpStatus.CONFLICT); if(repository.existsByPhone(request.phone())) throw new BusinessException(ErrorCode.USER_PHONE_ALREADY_EXISTS,"手机号已存在",HttpStatus.CONFLICT); user.setUsername(request.username()); user.setPhone(request.phone()); user.setPasswordHash(passwordEncoder.encode(request.password())); user.setNickname(request.nickname()); user.setRole(UserRole.USER); user.setStatus(UserStatus.ACTIVE); user.setTokenVersion(0); return repository.save(user); }
    @Transactional public CurrentUserResponse updateProfile(UpdateProfileRequest request) {
        UserEntity user = current(); user.setNickname(request.nickname()); user.setAvatarUrl(request.avatarUrl()); return toResponse(user);
    }
    @Transactional(readOnly = true) public CurrentUserResponse me() { return toResponse(current()); }
    public UserEntity current() { return repository.findById(userContext.requireUserId()).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在", HttpStatus.UNAUTHORIZED)); }
    public CurrentUserResponse toResponse(UserEntity user) { return new CurrentUserResponse(user.getId(), user.getUsername(), maskPhone(user.getPhone()), user.getNickname(), user.getAvatarUrl(), user.getRole(), user.getStatus()); }
    private String maskPhone(String phone) { return phone == null || phone.length() < 7 ? phone : phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4); }
}
