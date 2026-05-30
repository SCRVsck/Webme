package com.webme.message.dto;
import java.time.Instant;
public class ReadReceiptDto{
private Long userId;private Instant readAt;
public Long getUserId(){return userId;}public void setUserId(Long v){this.userId=v;}
public Instant getReadAt(){return readAt;}public void setReadAt(Instant v){this.readAt=v;}}