package com.lottery.admin.security.context;

import com.lottery.admin.user.entity.UserRole;
import java.util.UUID;

public record CurrentUser(UUID userId, String username, UserRole role) { }
