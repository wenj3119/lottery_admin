package com.lottery.admin.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.time.Duration;

@ConfigurationProperties(prefix = "app.security.jwt")
public class JwtProperties {
    private Duration accessTokenTtl = Duration.ofMinutes(15);
    private Duration refreshTokenTtl = Duration.ofDays(7);
    private String secret;
    public Duration getAccessTokenTtl() { return accessTokenTtl; } public void setAccessTokenTtl(Duration v) { accessTokenTtl = v; }
    public Duration getRefreshTokenTtl() { return refreshTokenTtl; } public void setRefreshTokenTtl(Duration v) { refreshTokenTtl = v; }
    public String getSecret() { return secret; } public void setSecret(String v) { secret = v; }
}
