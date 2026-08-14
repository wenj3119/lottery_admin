package com.lottery.admin.user.dto;
import jakarta.validation.constraints.Size;
public record UpdateProfileRequest(@Size(max = 80) String nickname, @Size(max = 500) String avatarUrl) { }
