package com.webme.group.dto;
import java.util.List;
public class GroupUserCreateRequest{
private String name;private List<Long> memberIds;
public String getName(){return name;}public void setName(String v){this.name=v;}
public List<Long> getMemberIds(){return memberIds;}public void setMemberIds(List<Long> v){this.memberIds=v;}}