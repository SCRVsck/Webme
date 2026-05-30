package com.webme.readreceipt;

import com.webme.websocket.StompWsTopics;
import com.webme.user.User;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import java.util.Map;

@Controller
public class ReadReceiptWsController{
private final ReadReceiptService service;private final SimpMessagingTemplate mt;
public ReadReceiptWsController(ReadReceiptService s,SimpMessagingTemplate m){service=s;mt=m;}

@MessageMapping("/read/mark")
public void mark(@Payload Map<String,Object> payload,@AuthenticationPrincipal User user){
Long lastMsgId=Long.valueOf(payload.get("lastMessageId").toString());
service.markAsRead(lastMsgId,user.getId());
mt.convertAndSend(StompWsTopics.readReceiptDest(user.getId()),Map.of("chatType",payload.get("chatType"),"chatId",payload.get("chatId"),"readByUserId",user.getId()));}}