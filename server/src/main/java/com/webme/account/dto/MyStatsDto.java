package com.webme.account.dto;
public class MyStatsDto{
private long friendCount;private long groupCount;private long sentMessageCount;private long receivedMessageCount;
public long getFriendCount(){return friendCount;}public void setFriendCount(long v){this.friendCount=v;}
public long getGroupCount(){return groupCount;}public void setGroupCount(long v){this.groupCount=v;}
public long getSentMessageCount(){return sentMessageCount;}public void setSentMessageCount(long v){this.sentMessageCount=v;}
public long getReceivedMessageCount(){return receivedMessageCount;}public void setReceivedMessageCount(long v){this.receivedMessageCount=v;}}