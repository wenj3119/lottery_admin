package com.lottery.admin.security.rate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Component
public class LoginRateLimiter {
    private static final Logger log = LoggerFactory.getLogger(LoginRateLimiter.class);
    private static final int MAX_FAILURES = 5; private static final Duration WINDOW = Duration.ofMinutes(5);
    private final StringRedisTemplate redis;
    public LoginRateLimiter(StringRedisTemplate redis) { this.redis = redis; }
    public boolean isBlocked(String username, String ip) { return count(username, ip) >= MAX_FAILURES; }
    public void recordFailure(String username, String ip) { change(username, ip, false); }
    public void recordSuccess(String username, String ip) { change(username, ip, true); }
    private long count(String username, String ip) { try { String value = redis.opsForValue().get(key(username, ip)); return value == null ? 0 : Long.parseLong(value); } catch (RuntimeException e) { log.warn("Login rate limiter unavailable; failing open"); return 0; } }
    private void change(String username, String ip, boolean clear) { try { String key = key(username, ip); if (clear) redis.delete(key); else { Long value = redis.opsForValue().increment(key); if (value != null && value == 1) redis.expire(key, WINDOW); } } catch (RuntimeException e) { log.warn("Login rate limiter unavailable; failing open"); } }
    private String key(String username, String ip) { return "auth:login:failure:" + username + ":" + ip; }
}
