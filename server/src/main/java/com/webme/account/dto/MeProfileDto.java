package com.webme.account.dto;
public class MeProfileDto{
private Long id;private String username;private String role;private String avatarUrl;private String bio;private String statusMessage;
private long friendCount;private long groupCount;
public Long getId(){return id;}public void setId(Long v){this.id=v;}
public String getUsername(){return username;}public void setUsername(String v){this.username=v;}
public String getRole(){return role;}public void setRole(String v){this.role=v;}
public String getAvatarUrl(){return avatarUrl;}public void setAvatarUrl(String v){this.avatarUrl=v;}
public String getBio(){return bio;}public void setBio(String v){this.bio=v;}
public String getStatusMessage(){return statusMessage;}public void setStatusMessage(String v){this.statusMessage=v;}
public long getFriendCount(){return friendCount;}public void setFriendCount(long v){this.friendCount=v;}
public long getGroupCount(){return groupCount;}public void setGroupCount(long v){this.groupCount=v;}}