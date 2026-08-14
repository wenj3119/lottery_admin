package com.lottery.admin.auth.dto;
import com.lottery.admin.user.entity.UserRole;
import java.util.UUID;
public record UserAuthResponse(UUID id, String username, String nickname, UserRole role) { }
