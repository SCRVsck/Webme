package com.webme.call;

import com.webme.websocket.StompWsTopics;
import com.webme.user.User;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import java.util.Map;
import java.util.UUID;

@Controller
public class CallSignalingWsController {
    private final CallSignalingService service;
    private final SimpMessagingTemplate mt;
    public CallSignalingWsController(CallSignalingService s, SimpMessagingTemplate m) { service = s; mt = m; }
    @MessageMapping("/call/offer")
    public void offer(@Payload Map<String, Object> p, @AuthenticationPrincipal User user) {
        Long calleeId = Long.valueOf(p.get("calleeId").toString());
        String callId = p.getOrDefault("callId", UUID.randomUUID().toString()).toString();
        service.initiateCall(callId, user.getId(), calleeId, p.getOrDefault("callType", "voice").toString());
        mt.convertAndSend(StompWsTopics.callDest(calleeId), Map.of("type", "offer", "callId", callId, "callerId", user.getId(), "callType", p.get("callType"), "sdp", p.get("sdp")));
    }
    @MessageMapping("/call/answer")
    public void answer(@Payload Map<String, Object> p, @AuthenticationPrincipal User user) {
        mt.convertAndSend(StompWsTopics.callDest(Long.valueOf(p.get("callerId").toString())), Map.of("type", "answer", "callId", p.get("callId"), "sdp", p.get("sdp")));
    }
    @MessageMapping("/call/ice-candidate")
    public void ice(@Payload Map<String, Object> p, @AuthenticationPrincipal User user) {
        mt.convertAndSend(StompWsTopics.callDest(Long.valueOf(p.get("targetUserId").toString())), Map.of("type", "ice-candidate", "callId", p.get("callId"), "candidate", p.get("candidate")));
    }
    @MessageMapping("/call/end")
    public void end(@Payload Map<String, Object> p, @AuthenticationPrincipal User user) {
        service.endCall(p.get("callId").toString());
        mt.convertAndSend(StompWsTopics.callDest(Long.valueOf(p.get("targetUserId").toString())), Map.of("type", "end", "callId", p.get("callId")));
    }
    @MessageMapping("/call/reject")
    public void reject(@Payload Map<String, Object> p, @AuthenticationPrincipal User user) {
        service.endCall(p.get("callId").toString());
        mt.convertAndSend(StompWsTopics.callDest(Long.valueOf(p.get("callerId").toString())), Map.of("type", "reject", "callId", p.get("callId")));
    }
}
