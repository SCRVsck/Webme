package com.webme.reaction;

import com.webme.websocket.StompPrincipalHelper;
import com.webme.websocket.StompWsTopics;
import com.webme.user.UserRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.security.Principal;
import java.util.Map;

@Controller
public class ReactionWsController {
    private final ReactionService service;
    private final SimpMessagingTemplate mt;
    private final UserRepository userRepo;

    public ReactionWsController(ReactionService s, SimpMessagingTemplate m, UserRepository r) {
        service = s; mt = m; userRepo = r;
    }

    @MessageMapping("/reaction/add")
    public void add(@Payload Map<String, Object> payload, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        Long msgId = Long.valueOf(payload.get("messageId").toString());
        String emoji = payload.get("emoji").toString();
        service.addReaction(msgId, userId, emoji);
        mt.convertAndSend(StompWsTopics.reactionDest(userId),
            Map.of("messageId", msgId, "emoji", emoji, "action", "add", "userId", userId));
    }

    @MessageMapping("/reaction/remove")
    public void remove(@Payload Map<String, Object> payload, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        Long msgId = Long.valueOf(payload.get("messageId").toString());
        String emoji = payload.get("emoji").toString();
        service.removeReaction(msgId, userId, emoji);
        mt.convertAndSend(StompWsTopics.reactionDest(userId),
            Map.of("messageId", msgId, "emoji", emoji, "action", "remove", "userId", userId));
    }
}
