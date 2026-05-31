package com.webme.call;

import com.webme.websocket.StompPrincipalHelper;
import com.webme.websocket.StompWsTopics;
import com.webme.user.UserRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import java.security.Principal;
import java.util.Map;
import java.util.UUID;

@Controller
public class CallSignalingWsController {
    private static final Logger log = LoggerFactory.getLogger(CallSignalingWsController.class);
    private final CallSignalingService service;
    private final SimpMessagingTemplate mt;
    private final UserRepository userRepo;

    public CallSignalingWsController(CallSignalingService s, SimpMessagingTemplate m, UserRepository r) {
        service = s; mt = m; userRepo = r;
    }

    @MessageMapping("/call/offer")
    public void offer(@Payload Map<String, Object> p, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        Long calleeId = Long.valueOf(p.get("calleeId").toString());
        Object rawCallId = p.get("callId");
        String callId = rawCallId != null ? rawCallId.toString() : UUID.randomUUID().toString();
        service.initiateCall(callId, userId, calleeId, p.getOrDefault("callType", "voice").toString());
        log.info("[Call] Received offer from {} to callee {}, forwarding to /topic/call.{}", userId, calleeId, calleeId);
        mt.convertAndSend(StompWsTopics.callDest(calleeId),
            Map.of("type", "offer", "callId", callId, "callerId", userId,
                   "callType", p.getOrDefault("callType", "voice"), "sdp", p.get("sdp")));
    }

    @MessageMapping("/call/answer")
    public void answer(@Payload Map<String, Object> p, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        mt.convertAndSend(StompWsTopics.callDest(Long.valueOf(p.get("callerId").toString())),
            Map.of("type", "answer", "callId", p.getOrDefault("callId", ""), "sdp", p.get("sdp")));
    }

    @MessageMapping("/call/ice-candidate")
    public void ice(@Payload Map<String, Object> p, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        mt.convertAndSend(StompWsTopics.callDest(Long.valueOf(p.get("targetUserId").toString())),
            Map.of("type", "ice-candidate", "callId", p.getOrDefault("callId", ""), "candidate", p.get("candidate")));
    }

    @MessageMapping("/call/end")
    public void end(@Payload Map<String, Object> p, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        Object callId = p.get("callId");
        if (callId != null) service.endCall(callId.toString());
        mt.convertAndSend(StompWsTopics.callDest(Long.valueOf(p.get("targetUserId").toString())),
            Map.of("type", "end", "callId", callId != null ? callId : ""));
    }

    @MessageMapping("/call/reject")
    public void reject(@Payload Map<String, Object> p, Principal principal) {
        Long userId = StompPrincipalHelper.extractUserId(principal, userRepo);
        if (userId == null) return;
        Object callId = p.get("callId");
        if (callId != null) service.endCall(callId.toString());
        mt.convertAndSend(StompWsTopics.callDest(Long.valueOf(p.get("callerId").toString())),
            Map.of("type", "reject", "callId", callId != null ? callId : ""));
    }
}
