package com.webme.message;
import com.webme.message.dto.ChatMessageResponse;
import com.webme.user.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageHistoryController{
private final ChatMessageRepository messageRepository;
private final com.webme.security.AesEncryptionService aesService;
private final com.webme.user.UserRepository userRepository;

public MessageHistoryController(ChatMessageRepository r,com.webme.security.AesEncryptionService a,com.webme.user.UserRepository u){this.messageRepository=r;this.aesService=a;this.userRepository=u;}

@GetMapping("/private/{otherUserId}")
public ResponseEntity<List<ChatMessageResponse>> getPrivateHistory(@AuthenticationPrincipal User me,@PathVariable Long otherUserId,@RequestParam(required=false) Long beforeId,@RequestParam(defaultValue="50") int limit){
List<ChatMessage> msgs;
if(beforeId!=null) msgs=messageRepository.findPrivateBefore(me.getId(),otherUserId,beforeId,PageRequest.of(0,limit));
else msgs=messageRepository.findPrivateLatest(me.getId(),otherUserId,PageRequest.of(0,limit));
java.util.Collections.reverse(msgs);
return ResponseEntity.ok(msgs.stream().map(this::toSimpleResponse).toList());}

@GetMapping("/group/{groupId}")
public ResponseEntity<List<ChatMessageResponse>> getGroupHistory(@AuthenticationPrincipal User me,@PathVariable Long groupId,@RequestParam(required=false) Long beforeId,@RequestParam(defaultValue="50") int limit){
List<ChatMessage> msgs;
if(beforeId!=null) msgs=messageRepository.findGroupBefore(groupId,beforeId,PageRequest.of(0,limit));
else msgs=messageRepository.findGroupLatest(groupId,PageRequest.of(0,limit));
java.util.Collections.reverse(msgs);
return ResponseEntity.ok(msgs.stream().map(this::toSimpleResponse).toList());}

private ChatMessageResponse toSimpleResponse(ChatMessage m){
ChatMessageResponse r=new ChatMessageResponse();
r.setId(m.getId());r.setType(m.getType());r.setMessageType(m.getMessageType().name());
r.setFromUserId(m.getFromUserId());r.setToUserId(m.getToUserId());r.setGroupId(m.getGroupId());
r.setClientMsgId(m.getClientMsgId());r.setEditedAt(m.getEditedAt());r.setDeletedAt(m.getDeletedAt());r.setCreatedAt(m.getCreatedAt());
r.setReplyToId(m.getReplyToId());r.setForwardedFrom(m.getForwardedFrom());
r.setReactions(new java.util.ArrayList<>());r.setReadBy(new java.util.ArrayList<>());r.setIsPinned(false);
if(m.getDeletedAt()!=null) r.setContent("This message was deleted");
else r.setContent(aesService.decrypt(m.getContentEnc()));
userRepository.findById(m.getFromUserId()).ifPresent(u->r.setFromUsername(u.getUsername()));
return r;}}