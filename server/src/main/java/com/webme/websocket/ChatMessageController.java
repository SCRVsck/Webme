package com.webme.websocket;

import com.webme.message.ChatMessagingService;
import com.webme.message.dto.ChatMessagePayload;
import com.webme.message.dto.ChatMessageResponse;
import com.webme.user.User;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

@Controller
public class ChatMessageController {
    private final ChatMessagingService messagingService;
    public ChatMessageController(ChatMessagingService s){this.messagingService=s;}

    @MessageMapping("/chat/send")
    public void handleChatMessage(@Payload ChatMessagePayload payload, @AuthenticationPrincipal User user) {
        if ("PRIVATE".equals(payload.getType())) messagingService.handlePrivateMessage(payload, user.getId());
        else if ("GROUP".equals(payload.getType())) messagingService.handleGroupMessage(payload, user.getId());
    }
}