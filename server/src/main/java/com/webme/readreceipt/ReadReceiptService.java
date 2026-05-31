package com.webme.readreceipt;

import com.webme.message.ChatMessageRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class ReadReceiptService{
private final MessageReadRepository repo;
private final ChatMessageRepository messageRepo;
public ReadReceiptService(MessageReadRepository r, ChatMessageRepository mr){this.repo=r;this.messageRepo=mr;}

@Transactional
public void markAsRead(Long messageId,Long userId){
if(!repo.existsByMessageIdAndUserId(messageId,userId)){
MessageRead mr=new MessageRead();mr.setMessageId(messageId);mr.setUserId(userId);repo.save(mr);}}

/** Returns the sender (fromUserId) of the given message, or empty if not found. */
public Optional<Long> getMessageSender(Long messageId){
return messageRepo.findById(messageId).map(m->m.getFromUserId());}

public boolean hasRead(Long messageId,Long userId){return repo.existsByMessageIdAndUserId(messageId,userId);}}