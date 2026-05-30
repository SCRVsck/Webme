package com.webme.call;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
public class CallSignalingService {
    private static final String PREFIX = "call:";
    private final StringRedisTemplate redis;
    public CallSignalingService(StringRedisTemplate r) { this.redis = r; }
    public void initiateCall(String callId, Long callerId, Long calleeId, String callType) {
        String key = PREFIX + callId;
        redis.opsForHash().put(key, "callerId", callerId.toString());
        redis.opsForHash().put(key, "calleeId", calleeId.toString());
        redis.opsForHash().put(key, "callType", callType);
        redis.expire(key, Duration.ofMinutes(5));
    }
    public void endCall(String callId) { redis.delete(PREFIX + callId); }
}
