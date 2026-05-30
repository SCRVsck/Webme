package com.webme.rate;

import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RateLimiterService {

    private static final String KEY_PREFIX = "msg-rate:";

    private final StringRedisTemplate redisTemplate;

    public RateLimiterService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Simple sliding window rate limit: max 50 messages per user per 10 seconds.
     */
    public void validateCanSend(Long userId) {
        String key = KEY_PREFIX + userId;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, Duration.ofSeconds(10));
        }
        if (count != null && count > 50) {
            throw new IllegalStateException("Sending too frequently, please try again later");
        }
    }
}
