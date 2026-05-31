package com.webme.websocket;

import com.webme.message.ChatMessagingService;
import com.webme.message.dto.ChatMessagePayload;
import com.webme.user.UserRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;
import java.security.Principal;

@Controller
public class ChatMessageController {
    private final ChatMessagingService messagingService;
    private final UserRepository userRepo;

    public ChatMessageController(ChatMessagingService s, UserRepository r) {
        messagingService = s; userRepo = r;
    }

    @MessageMapping("/chat/send")
    public void handleChatMessage(@Payload ChatMessagePayload payload, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        if ("PRIVATE".equals(payload.getType())) messagingService.handlePrivateMessage(payload, userId);
        else if ("GROUP".equals(payload.getType())) messagingService.handleGroupMessage(payload, userId);
    }
}
