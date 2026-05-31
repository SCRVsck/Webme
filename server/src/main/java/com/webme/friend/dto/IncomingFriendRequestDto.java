package com.webme.friend.dto;
import java.time.Instant;
public class IncomingFriendRequestDto{
private Long id;private Long fromUserId;private String fromUsername;private String fromAvatarUrl;private Instant createdAt;
public IncomingFriendRequestDto(){}
public Long getId(){return id;}public void setId(Long v){this.id=v;}
public Long getFromUserId(){return fromUserId;}public void setFromUserId(Long v){this.fromUserId=v;}
public String getFromUsername(){return fromUsername;}public void setFromUsername(String v){this.fromUsername=v;}
public String getFromAvatarUrl(){return fromAvatarUrl;}public void setFromAvatarUrl(String v){this.fromAvatarUrl=v;}
public Instant getCreatedAt(){return createdAt;}public void setCreatedAt(Instant v){this.createdAt=v;}}
