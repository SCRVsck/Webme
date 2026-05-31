package com.webme.readreceipt;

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
public class ReadReceiptWsController {
    private final ReadReceiptService service;
    private final SimpMessagingTemplate mt;
    private final UserRepository userRepo;

    public ReadReceiptWsController(ReadReceiptService s, SimpMessagingTemplate m, UserRepository r) {
        service = s; mt = m; userRepo = r;
    }

    @MessageMapping("/read/mark")
    public void mark(@Payload Map<String, Object> payload, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        Long lastMsgId = Long.valueOf(payload.get("lastMessageId").toString());
        service.markAsRead(lastMsgId, userId);
        // Send read receipt to the message sender (not the reader)
        service.getMessageSender(lastMsgId).ifPresent(senderId -> {
            mt.convertAndSend(StompWsTopics.readReceiptDest(senderId),
                Map.of("chatType", payload.get("chatType"), "chatId", payload.get("chatId"),
                       "readByUserId", userId, "messageIds", java.util.List.of(lastMsgId)));
        });
    }
}
