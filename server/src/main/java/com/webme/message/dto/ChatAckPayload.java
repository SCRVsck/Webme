package com.webme.message.dto;
public class ChatAckPayload{
public ChatAckPayload(){}
public ChatAckPayload(String c,Long s){this.clientMsgId=c;this.serverMsgId=s;}
private String clientMsgId;private Long serverMsgId;
public String getClientMsgId(){return clientMsgId;}public void setClientMsgId(String v){this.clientMsgId=v;}
public Long getServerMsgId(){return serverMsgId;}public void setServerMsgId(Long v){this.serverMsgId=v;}}