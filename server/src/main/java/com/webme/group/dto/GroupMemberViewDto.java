package com.webme.group.dto;
public class GroupMemberViewDto{
private Long userId;private String username;private String avatarUrl;private String role;private boolean isOnline;
public Long getUserId(){return userId;}public void setUserId(Long v){this.userId=v;}
public String getUsername(){return username;}public void setUsername(String v){this.username=v;}
public String getAvatarUrl(){return avatarUrl;}public void setAvatarUrl(String v){this.avatarUrl=v;}
public String getRole(){return role;}public void setRole(String v){this.role=v;}
public boolean getIsOnline(){return isOnline;}public void setIsOnline(boolean v){this.isOnline=v;}}