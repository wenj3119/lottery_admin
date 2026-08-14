package com.lottery.admin.auth.token;

import com.lottery.admin.auth.entity.RefreshTokenEntity;
import com.lottery.admin.auth.repository.RefreshTokenRepository;
import com.lottery.admin.common.exception.*;
import com.lottery.admin.security.jwt.JwtProperties;
import com.lottery.admin.user.entity.UserEntity;
import com.lottery.admin.user.entity.UserStatus;
import com.lottery.admin.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {
    public record IssuedToken(String rawToken, RefreshTokenEntity entity) { }
    private final RefreshTokenRepository repository; private final UserRepository users; private final JwtProperties properties; private final SecureRandom random = new SecureRandom();
    public RefreshTokenService(RefreshTokenRepository repository, UserRepository users, JwtProperties properties) { this.repository = repository; this.users = users; this.properties = properties; }
    @Transactional public IssuedToken issue(UserEntity user) {
        byte[] bytes = new byte[32]; random.nextBytes(bytes); String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshTokenEntity entity = new RefreshTokenEntity(); entity.setUserId(user.getId()); entity.setTokenHash(hash(raw)); entity.setExpiresAt(Instant.now().plus(properties.getRefreshTokenTtl()));
        return new IssuedToken(raw, repository.save(entity));
    }
    @Transactional public IssuedToken rotate(String rawToken) {
        RefreshTokenEntity old = repository.findByTokenHashForUpdate(hash(rawToken)).orElseThrow(() -> invalid(ErrorCode.AUTH_REFRESH_TOKEN_INVALID, "Refresh Token 无效"));
        if (old.getRevokedAt() != null) {
            if (old.getReplacedByTokenId() != null) throw invalid(ErrorCode.AUTH_REFRESH_TOKEN_REUSED, "Refresh Token 已被使用", HttpStatus.UNAUTHORIZED);
            throw invalid(ErrorCode.AUTH_REFRESH_TOKEN_REVOKED, "Refresh Token 已撤销", HttpStatus.UNAUTHORIZED);
        }
        if (old.getExpiresAt().isBefore(Instant.now())) throw invalid(ErrorCode.AUTH_REFRESH_TOKEN_EXPIRED, "Refresh Token 已过期", HttpStatus.UNAUTHORIZED);
        UserEntity user = users.findById(old.getUserId()).orElseThrow(() -> invalid(ErrorCode.USER_NOT_FOUND, "用户不存在", HttpStatus.UNAUTHORIZED));
        checkActive(user);
        IssuedToken next = issue(user); old.setRevokedAt(Instant.now()); old.setLastUsedAt(Instant.now()); old.setReplacedByTokenId(next.entity().getId()); repository.save(old); return next;
    }
    @Transactional public void revoke(String rawToken) {
        repository.findByTokenHashForUpdate(hash(rawToken)).ifPresent(token -> { if (token.getRevokedAt() == null) { token.setRevokedAt(Instant.now()); repository.save(token); } });
    }
    private void checkActive(UserEntity user) { if (user.getStatus() == UserStatus.FROZEN) throw invalid(ErrorCode.USER_FROZEN, "用户已被冻结", HttpStatus.FORBIDDEN); if (user.getStatus() == UserStatus.DISABLED) throw invalid(ErrorCode.USER_DISABLED, "用户已禁用", HttpStatus.FORBIDDEN); }
    private BusinessException invalid(ErrorCode code, String message) { return invalid(code, message, HttpStatus.BAD_REQUEST); }
    private BusinessException invalid(ErrorCode code, String message, HttpStatus status) { return new BusinessException(code, message, status); }
    public static String hash(String raw) { try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8))); } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); } }
}
