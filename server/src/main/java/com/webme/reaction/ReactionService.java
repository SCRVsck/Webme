package com.webme.reaction;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ReactionService{
private final MessageReactionRepository repo;
public ReactionService(MessageReactionRepository r){this.repo=r;}

public List<Map<String,Object>> addReaction(Long messageId,Long userId,String emoji){
if(!repo.findByMessageIdAndUserIdAndEmoji(messageId,userId,emoji).isPresent()){
MessageReaction mr=new MessageReaction();mr.setMessageId(messageId);mr.setUserId(userId);mr.setEmoji(emoji);repo.save(mr);}
return getReactions(messageId);}

public List<Map<String,Object>> removeReaction(Long messageId,Long userId,String emoji){
repo.deleteByMessageIdAndUserIdAndEmoji(messageId,userId,emoji);
return getReactions(messageId);}

public List<Map<String,Object>> getReactions(Long messageId){
List<MessageReaction> all=repo.findByMessageId(messageId);
Map<String,List<Long>> grouped=new LinkedHashMap<>();
for(MessageReaction r:all){grouped.computeIfAbsent(r.getEmoji(),k->new ArrayList<>()).add(r.getUserId());}
List<Map<String,Object>> result=new ArrayList<>();
grouped.forEach((emoji,userIds)->result.add(Map.of("emoji",emoji,"userIds",userIds,"count",userIds.size())));
return result;}}