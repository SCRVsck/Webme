package com.webme.reaction;

import com.webme.websocket.StompWsTopics;
import com.webme.user.User;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import java.util.Map;

@Controller
public class ReactionWsController{
private final ReactionService service;private final SimpMessagingTemplate mt;
public ReactionWsController(ReactionService s,SimpMessagingTemplate m){service=s;mt=m;}

@MessageMapping("/reaction/add")
public void add(@Payload Map<String,Object> payload,@AuthenticationPrincipal User user){
Long msgId=Long.valueOf(payload.get("messageId").toString());
String emoji=payload.get("emoji").toString();
service.addReaction(msgId,user.getId(),emoji);
mt.convertAndSend(StompWsTopics.reactionDest(user.getId()),Map.of("messageId",msgId,"emoji",emoji,"action","add","userId",user.getId()));}

@MessageMapping("/reaction/remove")
public void remove(@Payload Map<String,Object> payload,@AuthenticationPrincipal User user){
Long msgId=Long.valueOf(payload.get("messageId").toString());
String emoji=payload.get("emoji").toString();
service.removeReaction(msgId,user.getId(),emoji);
mt.convertAndSend(StompWsTopics.reactionDest(user.getId()),Map.of("messageId",msgId,"emoji",emoji,"action","remove","userId",user.getId()));}}