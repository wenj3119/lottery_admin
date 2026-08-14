package com.lottery.admin.security.jwt;

import com.lottery.admin.common.exception.*;
import com.lottery.admin.user.entity.UserEntity;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {
    private final JwtProperties properties;
    private SecretKey key;
    public JwtTokenProvider(JwtProperties properties) { this.properties = properties; }

    @PostConstruct
    void validateSecret() {
        if (properties.getSecret() == null || properties.getSecret().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET must contain at least 256 bits");
        }
        key = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(UserEntity user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(user.getId().toString()).claim("userId", user.getId().toString())
                .claim("username", user.getUsername()).claim("role", user.getRole().name()).claim("tokenVersion", user.getTokenVersion())
                .issuedAt(Date.from(now)).expiration(Date.from(now.plus(properties.getAccessTokenTtl())))
                .id(UUID.randomUUID().toString()).signWith(key).compact();
    }

    public Claims parse(String token) {
        try { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
        catch (ExpiredJwtException e) { throw new BusinessException(ErrorCode.AUTH_TOKEN_EXPIRED, "Access Token 已过期", HttpStatus.UNAUTHORIZED); }
        catch (JwtException | IllegalArgumentException e) { throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID, "Access Token 无效", HttpStatus.UNAUTHORIZED); }
    }
}
