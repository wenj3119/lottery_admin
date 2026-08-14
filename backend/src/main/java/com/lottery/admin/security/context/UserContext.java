package com.lottery.admin.security.context;

import com.lottery.admin.common.exception.*;
import com.lottery.admin.user.entity.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class UserContext {
    public CurrentUser requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CurrentUser user)) {
            throw new BusinessException(ErrorCode.AUTH_UNAUTHORIZED, "请先登录", HttpStatus.UNAUTHORIZED);
        }
        return user;
    }
    public UUID requireUserId() { return requireCurrentUser().userId(); }
    public UserRole requireRole() { return requireCurrentUser().role(); }
}
