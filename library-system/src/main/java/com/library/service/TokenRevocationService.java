package com.library.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenRevocationService {

    private static final String KEY_PREFIX = "auth:revoked:jti:";

    private final Map<String, Instant> localRevocations = new ConcurrentHashMap<>();

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    public void revoke(String jti, Date expiresAt) {
        if (jti == null || jti.isBlank()) return;
        Instant expiry = expiresAt == null ? Instant.now().plus(Duration.ofHours(1)) : expiresAt.toInstant();
        localRevocations.put(jti, expiry);
        if (redisTemplate != null) {
            try {
                Duration ttl = Duration.between(Instant.now(), expiry);
                redisTemplate.opsForValue().set(KEY_PREFIX + jti, "1", !ttl.isNegative() && !ttl.isZero() ? ttl : Duration.ofMinutes(1));
            } catch (Exception ignored) {
                // The in-memory revocation still protects this instance.
            }
        }
    }

    public boolean isRevoked(String jti) {
        if (jti == null || jti.isBlank()) return true;
        Instant localExpiry = localRevocations.get(jti);
        if (localExpiry != null) {
            if (localExpiry.isAfter(Instant.now())) return true;
            localRevocations.remove(jti, localExpiry);
        }
        if (redisTemplate == null) return true;
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(KEY_PREFIX + jti));
        } catch (Exception e) {
            return true;
        }
    }
}
