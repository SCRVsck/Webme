package com.webme.message.dto;
import java.time.Instant;import java.util.List;
public class ChatMessageResponse{
private Long id;private String type;private String messageType;private Long fromUserId;private String fromUsername;
private Long toUserId;private Long groupId;private String content;private String clientMsgId;
private Long replyToId;private String replyToContent;private String replyToUsername;
private Long forwardedFrom;private Instant editedAt;private Instant deletedAt;private Instant createdAt;
private List<ReactionDto> reactions;private List<ReadReceiptDto> readBy;private boolean isPinned;
public Long getId(){return id;}public void setId(Long v){this.id=v;}
public String getType(){return type;}public void setType(String v){this.type=v;}
public String getMessageType(){return messageType;}public void setMessageType(String v){this.messageType=v;}
public Long getFromUserId(){return fromUserId;}public void setFromUserId(Long v){this.fromUserId=v;}
public String getFromUsername(){return fromUsername;}public void setFromUsername(String v){this.fromUsername=v;}
public Long getToUserId(){return toUserId;}public void setToUserId(Long v){this.toUserId=v;}
public Long getGroupId(){return groupId;}public void setGroupId(Long v){this.groupId=v;}
public String getContent(){return content;}public void setContent(String v){this.content=v;}
public String getClientMsgId(){return clientMsgId;}public void setClientMsgId(String v){this.clientMsgId=v;}
public Long getReplyToId(){return replyToId;}public void setReplyToId(Long v){this.replyToId=v;}
public String getReplyToContent(){return replyToContent;}public void setReplyToContent(String v){this.replyToContent=v;}
public String getReplyToUsername(){return replyToUsername;}public void setReplyToUsername(String v){this.replyToUsername=v;}
public Long getForwardedFrom(){return forwardedFrom;}public void setForwardedFrom(Long v){this.forwardedFrom=v;}
public Instant getEditedAt(){return editedAt;}public void setEditedAt(Instant v){this.editedAt=v;}
public Instant getDeletedAt(){return deletedAt;}public void setDeletedAt(Instant v){this.deletedAt=v;}
public Instant getCreatedAt(){return createdAt;}public void setCreatedAt(Instant v){this.createdAt=v;}
public List<ReactionDto> getReactions(){return reactions;}public void setReactions(List<ReactionDto> v){this.reactions=v;}
public List<ReadReceiptDto> getReadBy(){return readBy;}public void setReadBy(List<ReadReceiptDto> v){this.readBy=v;}
public boolean getIsPinned(){return isPinned;}public void setIsPinned(boolean v){this.isPinned=v;}}