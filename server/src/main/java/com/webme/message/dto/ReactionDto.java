package com.webme.message.dto;
import java.util.List;
public class ReactionDto{
private String emoji;private List<Long> userIds;private int count;
public String getEmoji(){return emoji;}public void setEmoji(String v){this.emoji=v;}
public List<Long> getUserIds(){return userIds;}public void setUserIds(List<Long> v){this.userIds=v;}
public int getCount(){return count;}public void setCount(int v){this.count=v;}}