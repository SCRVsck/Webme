package com.webme.message;
import com.webme.message.dto.ChatMessagePayload;
import com.webme.message.dto.ChatMessageResponse;
public interface ChatMessagingService{
ChatMessageResponse handlePrivateMessage(ChatMessagePayload payload,Long fromUserId);
ChatMessageResponse handleGroupMessage(ChatMessagePayload payload,Long fromUserId);}