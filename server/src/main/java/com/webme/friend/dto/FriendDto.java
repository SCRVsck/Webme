package com.webme.friend.dto;
public class FriendDto{
private Long id;private String username;private String avatarUrl;private String bio;private String statusMessage;private boolean isOnline;
public FriendDto(){}
public Long getId(){return id;}public void setId(Long v){this.id=v;}
public String getUsername(){return username;}public void setUsername(String v){this.username=v;}
public String getAvatarUrl(){return avatarUrl;}public void setAvatarUrl(String v){this.avatarUrl=v;}
public String getBio(){return bio;}public void setBio(String v){this.bio=v;}
public String getStatusMessage(){return statusMessage;}public void setStatusMessage(String v){this.statusMessage=v;}
public boolean getIsOnline(){return isOnline;}public void setIsOnline(boolean v){this.isOnline=v;}}
