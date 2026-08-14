package com.lottery.admin.user.dto;
import com.lottery.admin.user.entity.*;
import java.util.UUID;
public record CurrentUserResponse(UUID id, String username, String phone, String nickname, String avatarUrl, UserRole role, UserStatus status) { }
