package com.webme.message;

import com.webme.message.dto.*;
import com.webme.security.AesEncryptionService;
import com.webme.rate.RateLimiterService;
import com.webme.user.UserRepository;
import com.webme.friend.FriendLinkRepository;
import com.webme.group.GroupMemberRepository;
import jakarta.transaction.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class ChatMessagingServiceImpl implements ChatMessagingService {
    private final ChatMessageRepository messageRepository;
    private final AesEncryptionService aesService;
    private final RateLimiterService rateLimiter;
    private final UserRepository userRepository;
    private final FriendLinkRepository friendLinkRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatMessagingServiceImpl(ChatMessageRepository mr, AesEncryptionService ae, RateLimiterService rl, UserRepository ur, FriendLinkRepository fr, GroupMemberRepository gm, SimpMessagingTemplate mt) {
        this.messageRepository=mr; this.aesService=ae; this.rateLimiter=rl; this.userRepository=ur; this.friendLinkRepository=fr; this.groupMemberRepository=gm; this.messagingTemplate=mt;
    }

    @Override @Transactional
    public ChatMessageResponse handlePrivateMessage(ChatMessagePayload p, Long fromUserId) {
        rateLimiter.validateCanSend(fromUserId);
        if (p.getToUserId()==null) throw new IllegalArgumentException("toUserId required");
        if (!friendLinkRepository.existsByOwnerUserIdAndPeerUserId(fromUserId, p.getToUserId())) throw new IllegalStateException("Can only message friends");
        Optional<ChatMessage> ex = messageRepository.findByFromUserIdAndClientMsgId(fromUserId, p.getClientMsgId());
        if (ex.isPresent()) return toResponse(ex.get());
        ChatMessage m = new ChatMessage(); m.setType("PRIVATE"); m.setFromUserId(fromUserId); m.setToUserId(p.getToUserId()); m.setClientMsgId(p.getClientMsgId()); m.setMessageType(parseMt(p.getMessageType()));
        m.setContentEnc(aesService.encrypt(p.getContent())); m.setContentSha256(sha256(p.getContent()));
        if (p.getReplyToId()!=null) m.setReplyToId(p.getReplyToId());
        if (p.getForwardedFrom()!=null) m.setForwardedFrom(p.getForwardedFrom());
        ChatMessage s = messageRepository.save(m); ChatMessageResponse r = toResponse(s);
        messagingTemplate.convertAndSend("/topic/priv."+p.getToUserId(), r);
        messagingTemplate.convertAndSend("/topic/privack."+fromUserId, new ChatAckPayload(p.getClientMsgId(), s.getId()));
        return r;
    }

    @Override @Transactional
    public ChatMessageResponse handleGroupMessage(ChatMessagePayload p, Long fromUserId) {
        rateLimiter.validateCanSend(fromUserId);
        if (p.getGroupId()==null) throw new IllegalArgumentException("groupId required");
        if (!groupMemberRepository.existsByGroupIdAndUserId(p.getGroupId(), fromUserId)) throw new IllegalStateException("Must be group member");
        Optional<ChatMessage> ex = messageRepository.findByFromUserIdAndClientMsgId(fromUserId, p.getClientMsgId());
        if (ex.isPresent()) return toResponse(ex.get());
        ChatMessage m = new ChatMessage(); m.setType("GROUP"); m.setFromUserId(fromUserId); m.setGroupId(p.getGroupId()); m.setClientMsgId(p.getClientMsgId()); m.setMessageType(parseMt(p.getMessageType()));
        m.setContentEnc(aesService.encrypt(p.getContent())); m.setContentSha256(sha256(p.getContent()));
        if (p.getReplyToId()!=null) m.setReplyToId(p.getReplyToId());
        ChatMessage s = messageRepository.save(m); ChatMessageResponse r = toResponse(s);
        messagingTemplate.convertAndSend("/topic/group."+p.getGroupId(), r);
        return r;
    }

    private MessageType parseMt(String t) { if(t==null)return MessageType.TEXT; try{return MessageType.valueOf(t);}catch(Exception e){return MessageType.TEXT;} }

    private ChatMessageResponse toResponse(ChatMessage m) {
        ChatMessageResponse r = new ChatMessageResponse();
        r.setId(m.getId());r.setType(m.getType());r.setMessageType(m.getMessageType().name());
        r.setFromUserId(m.getFromUserId());r.setToUserId(m.getToUserId());r.setGroupId(m.getGroupId());
        r.setClientMsgId(m.getClientMsgId());r.setEditedAt(m.getEditedAt());r.setDeletedAt(m.getDeletedAt());r.setCreatedAt(m.getCreatedAt());
        r.setReplyToId(m.getReplyToId());r.setForwardedFrom(m.getForwardedFrom());
        r.setReactions(new ArrayList<>());r.setReadBy(new ArrayList<>());r.setIsPinned(false);
        if(m.getDeletedAt()!=null)r.setContent("This message was deleted");
        else r.setContent(aesService.decrypt(m.getContentEnc()));
        userRepository.findById(m.getFromUserId()).ifPresent(u->r.setFromUsername(u.getUsername()));
        return r;
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return "";
        }
    }
}