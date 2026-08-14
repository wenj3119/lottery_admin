package com.lottery.admin.auth.service;

import com.lottery.admin.auth.dto.*;
import com.lottery.admin.auth.token.RefreshTokenService;
import com.lottery.admin.common.exception.*;
import com.lottery.admin.security.jwt.*;
import com.lottery.admin.security.rate.LoginRateLimiter;
import com.lottery.admin.user.entity.*;
import com.lottery.admin.user.repository.UserRepository;
import com.lottery.admin.user.service.UserService;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository users; private final UserService userService; private final PasswordEncoder encoder; private final JwtTokenProvider jwt; private final JwtProperties properties; private final RefreshTokenService refreshTokens; private final LoginRateLimiter limiter;
    public AuthService(UserRepository users, UserService userService, PasswordEncoder encoder, JwtTokenProvider jwt, JwtProperties properties, RefreshTokenService refreshTokens, LoginRateLimiter limiter) { this.users = users; this.userService = userService; this.encoder = encoder; this.jwt = jwt; this.properties = properties; this.refreshTokens = refreshTokens; this.limiter = limiter; }
    @Transactional public void register(RegisterRequest request) { userService.register(request); }
    @Transactional public AuthTokenResponse login(LoginRequest request, String ip) {
        if (limiter.isBlocked(request.username(), ip)) throw new BusinessException(ErrorCode.AUTH_LOGIN_RATE_LIMITED, "登录尝试过于频繁，请稍后再试", HttpStatus.TOO_MANY_REQUESTS);
        UserEntity user = users.findByUsername(request.username()).orElse(null);
        if (user == null || !encoder.matches(request.password(), user.getPasswordHash())) { limiter.recordFailure(request.username(), ip); log.warn("Login failed username={} ip={}", request.username(), ip); throw new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS, "用户名或密码错误", HttpStatus.UNAUTHORIZED); }
        if (user.getStatus() == UserStatus.FROZEN) throw new BusinessException(ErrorCode.USER_FROZEN, "用户已被冻结", HttpStatus.FORBIDDEN);
        if (user.getStatus() == UserStatus.DISABLED) throw new BusinessException(ErrorCode.USER_DISABLED, "用户已禁用", HttpStatus.FORBIDDEN);
        limiter.recordSuccess(request.username(), ip); RefreshTokenService.IssuedToken refresh = refreshTokens.issue(user); log.info("Login succeeded username={} userId={}", user.getUsername(), user.getId()); return response(user, refresh);
    }
    @Transactional public AuthTokenResponse refresh(String rawToken) { RefreshTokenService.IssuedToken next = refreshTokens.rotate(rawToken); UserEntity user = users.findById(next.entity().getUserId()).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在", HttpStatus.UNAUTHORIZED)); return response(user, next); }
    @Transactional public void logout(String rawToken) { refreshTokens.revoke(rawToken); }
    private AuthTokenResponse response(UserEntity user, RefreshTokenService.IssuedToken refresh) { return new AuthTokenResponse(jwt.createAccessToken(user), refresh.rawToken(), "Bearer", properties.getAccessTokenTtl().toSeconds(), new UserAuthResponse(user.getId(), user.getUsername(), user.getNickname(), user.getRole())); }
}
