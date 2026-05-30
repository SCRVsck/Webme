package com.webme.presence;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PresenceService {

    private static final Logger log = LoggerFactory.getLogger(PresenceService.class);

    private static final String SESSIONS_PREFIX = "presence:sessions:";
    private static final String SESSION_OWNER_PREFIX = "presence:session-owner:";
    private static final String HEARTBEAT_PREFIX = "presence:heartbeat:";

    /** Heartbeat TTL: client sends every 15s, session considered dead after 25s without heartbeat */
    private static final Duration HEARTBEAT_TTL = Duration.ofSeconds(25);

    private final StringRedisTemplate redisTemplate;

    public PresenceService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void markOnline(Long userId, String sessionId) {
        if (userId == null || sessionId == null || sessionId.isBlank()) {
            return;
        }
        String sessionsKey = SESSIONS_PREFIX + userId;
        String ownerKey = SESSION_OWNER_PREFIX + sessionId;
        String heartbeatKey = HEARTBEAT_PREFIX + sessionId;
        redisTemplate.opsForValue().set(ownerKey, userId.toString());
        redisTemplate.opsForSet().add(sessionsKey, sessionId);
        redisTemplate.opsForValue().set(heartbeatKey, "1", HEARTBEAT_TTL);
    }

    /** Refresh session heartbeat (called when client message is received) */
    public void refreshSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        redisTemplate.opsForValue().set(HEARTBEAT_PREFIX + sessionId, "1", HEARTBEAT_TTL);
    }

    public void removeSessionBySessionId(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        String ownerKey = SESSION_OWNER_PREFIX + sessionId;
        String userIdStr = redisTemplate.opsForValue().get(ownerKey);
        redisTemplate.delete(ownerKey);
        redisTemplate.delete(HEARTBEAT_PREFIX + sessionId);
        if (userIdStr == null) {
            return;
        }
        Long userId;
        try {
            userId = Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            return;
        }
        String sessionsKey = SESSIONS_PREFIX + userId;
        redisTemplate.opsForSet().remove(sessionsKey, sessionId);
        Long remaining = redisTemplate.opsForSet().size(sessionsKey);
        if (remaining == null || remaining == 0) {
            redisTemplate.delete(sessionsKey);
        }
    }

    public boolean isOnline(Long userId) {
        if (userId == null) {
            return false;
        }
        String sessionsKey = SESSIONS_PREFIX + userId;
        Long size = redisTemplate.opsForSet().size(sessionsKey);
        return size != null && size > 0;
    }

    /**
     * Scan all owner keys, remove sessions with expired heartbeat.
     * Called by scheduled task to handle abnormal disconnections (closed browser, network loss, server restart).
     */
    public int cleanStaleSessions() {
        Set<String> allOwnerKeys = redisTemplate.keys(SESSION_OWNER_PREFIX + "*");
        if (allOwnerKeys == null || allOwnerKeys.isEmpty()) {
            return 0;
        }
        Set<String> staleSessionIds = new HashSet<>();
        for (String ownerKey : allOwnerKeys) {
            String sessionId = ownerKey.substring(SESSION_OWNER_PREFIX.length());
            String heartbeatKey = HEARTBEAT_PREFIX + sessionId;
            if (Boolean.FALSE.equals(redisTemplate.hasKey(heartbeatKey))) {
                staleSessionIds.add(sessionId);
            }
        }
        for (String sessionId : staleSessionIds) {
            removeSessionBySessionId(sessionId);
            log.info("[Presence] Cleaned stale session sessionId={}", sessionId);
        }
        return staleSessionIds.size();
    }
}
