package com.webme.group;

import com.webme.group.dto.*;
import com.webme.friend.FriendLinkRepository;
import com.webme.presence.PresenceService;
import com.webme.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GroupMembershipService{
private final GroupRepository groupRepo;private final GroupMemberRepository memberRepo;
private final FriendLinkRepository friendRepo;private final UserRepository userRepo;private final PresenceService presence;

public GroupMembershipService(GroupRepository g,GroupMemberRepository m,FriendLinkRepository f,UserRepository u,PresenceService p){groupRepo=g;memberRepo=m;friendRepo=f;userRepo=u;presence=p;}

@Transactional
public Long createGroup(String name,Long ownerId,List<Long> memberIds){
Group g=new Group();g.setName(name);g.setOwnerId(ownerId);g=groupRepo.save(g);
GroupMember owner=new GroupMember();owner.setGroupId(g.getId());owner.setUserId(ownerId);owner.setRole(GroupMemberRole.OWNER);memberRepo.save(owner);
if(memberIds!=null)for(Long uid:memberIds){
if(!friendRepo.existsByOwnerUserIdAndPeerUserId(ownerId,uid))continue;
if(!memberRepo.existsByGroupIdAndUserId(g.getId(),uid)){
GroupMember m=new GroupMember();m.setGroupId(g.getId());m.setUserId(uid);m.setRole(GroupMemberRole.MEMBER);memberRepo.save(m);}}
return g.getId();}

public List<GroupSummaryDto>getUserGroups(Long userId,String keyword){
return groupRepo.findByMemberUserId(userId,keyword==null?"":keyword).stream().map(g->{
GroupSummaryDto d=new GroupSummaryDto();d.setId(g.getId());d.setName(g.getName());d.setAvatarUrl(g.getAvatarUrl());
d.setMemberCount((int)memberRepo.countByGroupId(g.getId()));return d;}).toList();}

public List<GroupMemberViewDto>getMembers(Long groupId){
return memberRepo.findByGroupId(groupId).stream().map(m->{
GroupMemberViewDto d=new GroupMemberViewDto();d.setUserId(m.getUserId());d.setRole(m.getRole().name());
userRepo.findById(m.getUserId()).ifPresent(u->{d.setUsername(u.getUsername());d.setAvatarUrl(u.getAvatarUrl());});
d.setIsOnline(presence.isOnline(m.getUserId()));return d;}).toList();}}