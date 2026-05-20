package com.app.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBean(name = "commonRedisTemplate")
public class CacheService {

    private final RedisTemplate<String, Object> commonRedisTemplate;

    public void set(String key, Object value) {
        commonRedisTemplate.opsForValue().set(key, value);
    }

    public void set(String key, Object value, Duration ttl) {
        commonRedisTemplate.opsForValue().set(key, value, ttl.toSeconds(), TimeUnit.SECONDS);
    }

    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key) {
        return Optional.ofNullable((T) commonRedisTemplate.opsForValue().get(key));
    }

    public boolean delete(String key) {
        return Boolean.TRUE.equals(commonRedisTemplate.delete(key));
    }

    public long deleteByPattern(String pattern) {
        Set<String> keys = commonRedisTemplate.keys(pattern);
        if (keys == null || keys.isEmpty()) return 0;
        Long n = commonRedisTemplate.delete(keys);
        return n == null ? 0 : n;
    }

    public boolean exists(String key) {
        return Boolean.TRUE.equals(commonRedisTemplate.hasKey(key));
    }

    public boolean expire(String key, Duration ttl) {
        return Boolean.TRUE.equals(
                commonRedisTemplate.expire(key, ttl.toSeconds(), TimeUnit.SECONDS));
    }

    public Long getExpireSeconds(String key) {
        return commonRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    public Long increment(String key) {
        return commonRedisTemplate.opsForValue().increment(key);
    }

    public Long incrementBy(String key, long delta) {
        return commonRedisTemplate.opsForValue().increment(key, delta);
    }

    // ── OTP / Rate-limit helpers ───────────────────────────────────────────

    /**
     * Store a value only if the key does NOT already exist.
     * Returns true if stored, false if key was already present.
     */
    public boolean setIfAbsent(String key, Object value, Duration ttl) {
        Boolean result = commonRedisTemplate.opsForValue()
                .setIfAbsent(key, value, ttl.toSeconds(), TimeUnit.SECONDS);
        return Boolean.TRUE.equals(result);
    }
}