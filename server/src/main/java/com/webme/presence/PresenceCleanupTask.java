package com.webme.presence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PresenceCleanupTask {

    private static final Logger log = LoggerFactory.getLogger(PresenceCleanupTask.class);

    private final PresenceService presenceService;

    public PresenceCleanupTask(PresenceService presenceService) {
        this.presenceService = presenceService;
    }

    @Scheduled(fixedRate = 15_000)
    public void cleanStalePresence() {
        int removed = presenceService.cleanStaleSessions();
        if (removed > 0) {
            log.info("[Presence] Scheduled cleanup complete, removed {} stale sessions", removed);
        }
    }
}
