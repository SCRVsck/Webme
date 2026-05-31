package com.webme.typing;

import com.webme.websocket.StompPrincipalHelper;
import com.webme.websocket.StompWsTopics;
import com.webme.user.UserRepository;
import com.webme.group.GroupMemberRepository;
import com.webme.group.GroupMember;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.security.Principal;
import java.util.Map;

@Controller
public class TypingWsController {
    private final TypingService service;
    private final SimpMessagingTemplate mt;
    private final UserRepository userRepo;
    private final GroupMemberRepository groupMemberRepo;

    public TypingWsController(TypingService s, SimpMessagingTemplate m, UserRepository r, GroupMemberRepository gm) {
        service = s; mt = m; userRepo = r; groupMemberRepo = gm;
    }

    @MessageMapping("/typing/ping")
    public void ping(@Payload Map<String, Object> payload, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        String chatType = payload.get("chatType").toString();
        Long chatId = Long.valueOf(payload.get("chatId").toString());
        service.setTyping(chatType, chatId, userId);
        Map<String, Object> body = Map.of("chatType", chatType, "chatId", chatId, "userId", userId);
        if ("PRIVATE".equals(chatType)) {
            // Send typing indicator to the other user, not back to sender
            mt.convertAndSend(StompWsTopics.typingDest(chatId), body);
        } else if ("GROUP".equals(chatType)) {
            // Send to all group members except the sender
            for (GroupMember m : groupMemberRepo.findByGroupId(chatId)) {
                if (!m.getUserId().equals(userId)) {
                    mt.convertAndSend(StompWsTopics.typingDest(m.getUserId()), body);
                }
            }
        }
    }
}
