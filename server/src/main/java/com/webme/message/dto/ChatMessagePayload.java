package com.webme.message.dto;
public class ChatMessagePayload{
private String type;private String content;private Long toUserId;private Long groupId;
private String clientMsgId;private Long replyToId;private Long forwardedFrom;private String messageType;
public String getType(){return type;}public void setType(String v){this.type=v;}
public String getContent(){return content;}public void setContent(String v){this.content=v;}
public Long getToUserId(){return toUserId;}public void setToUserId(Long v){this.toUserId=v;}
public Long getGroupId(){return groupId;}public void setGroupId(Long v){this.groupId=v;}
public String getClientMsgId(){return clientMsgId;}public void setClientMsgId(String v){this.clientMsgId=v;}
public Long getReplyToId(){return replyToId;}public void setReplyToId(Long v){this.replyToId=v;}
public Long getForwardedFrom(){return forwardedFrom;}public void setForwardedFrom(Long v){this.forwardedFrom=v;}
public String getMessageType(){return messageType;}public void setMessageType(String v){this.messageType=v;}}