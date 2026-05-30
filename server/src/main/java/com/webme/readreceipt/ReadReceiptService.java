package com.webme.readreceipt;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class ReadReceiptService{
private final MessageReadRepository repo;
public ReadReceiptService(MessageReadRepository r){this.repo=r;}

@Transactional
public void markAsRead(Long messageId,Long userId){
if(!repo.existsByMessageIdAndUserId(messageId,userId)){
MessageRead mr=new MessageRead();mr.setMessageId(messageId);mr.setUserId(userId);repo.save(mr);}}

public boolean hasRead(Long messageId,Long userId){return repo.existsByMessageIdAndUserId(messageId,userId);}}