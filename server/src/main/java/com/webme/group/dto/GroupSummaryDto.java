package com.webme.group.dto;
public class GroupSummaryDto{
private Long id;private String name;private String avatarUrl;private int memberCount;
public Long getId(){return id;}public void setId(Long v){this.id=v;}
public String getName(){return name;}public void setName(String v){this.name=v;}
public String getAvatarUrl(){return avatarUrl;}public void setAvatarUrl(String v){this.avatarUrl=v;}
public int getMemberCount(){return memberCount;}public void setMemberCount(int v){this.memberCount=v;}}