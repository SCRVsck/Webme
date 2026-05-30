package com.webme.typing;

import com.webme.websocket.StompWsTopics;
import com.webme.user.User;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import java.util.Map;

@Controller
public class TypingWsController{
private final TypingService service;private final SimpMessagingTemplate mt;
public TypingWsController(TypingService s,SimpMessagingTemplate m){service=s;mt=m;}

@MessageMapping("/typing/ping")
public void ping(@Payload Map<String,Object> payload,@AuthenticationPrincipal User user){
String chatType=payload.get("chatType").toString();
Long chatId=Long.valueOf(payload.get("chatId").toString());
service.setTyping(chatType,chatId,user.getId());
mt.convertAndSend(StompWsTopics.typingDest(user.getId()),Map.of("chatType",chatType,"chatId",chatId,"userId",user.getId()));}}