package com.webme.friend;

import com.webme.friend.dto.*;
import com.webme.user.User;
import com.webme.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class FriendService{
private final FriendRequestRepository requestRepo;
private final FriendLinkRepository linkRepo;
private final UserRepository userRepo;

public FriendService(FriendRequestRepository r,FriendLinkRepository l,UserRepository u){requestRepo=r;linkRepo=l;userRepo=u;}

@Transactional
public void sendInvite(Long fromUserId,Long peerId){
if(linkRepo.existsByOwnerUserIdAndPeerUserId(fromUserId,peerId))throw new IllegalArgumentException("Already friends");
if(requestRepo.existsByFromUserIdAndToUserId(fromUserId,peerId))throw new IllegalArgumentException("Request already sent");
if(requestRepo.existsByFromUserIdAndToUserId(peerId,fromUserId)){acceptRequest(peerId,fromUserId);return;}
FriendRequest fr=new FriendRequest();fr.setFromUserId(fromUserId);fr.setToUserId(peerId);requestRepo.save(fr);}

@Transactional
public void acceptRequest(Long fromUserId,Long toUserId){
FriendRequest req=requestRepo.findByFromUserIdAndToUserId(fromUserId,toUserId)
.orElseThrow(()->new IllegalArgumentException("Request not found"));
requestRepo.delete(req);
requestRepo.findByFromUserIdAndToUserId(toUserId,fromUserId).ifPresent(requestRepo::delete);
if(!linkRepo.existsByOwnerUserIdAndPeerUserId(fromUserId,toUserId)){
FriendLink a=new FriendLink();a.setOwnerUserId(fromUserId);a.setPeerUserId(toUserId);linkRepo.save(a);}
if(!linkRepo.existsByOwnerUserIdAndPeerUserId(toUserId,fromUserId)){
FriendLink b=new FriendLink();b.setOwnerUserId(toUserId);b.setPeerUserId(fromUserId);linkRepo.save(b);}}

public void declineRequest(Long requestId,Long toUserId){
FriendRequest req=requestRepo.findById(requestId)
.orElseThrow(()->new IllegalArgumentException("Request not found"));
if(!req.getToUserId().equals(toUserId))throw new IllegalArgumentException("Not your request");
requestRepo.delete(req);}

public void removeFriend(Long userId,Long peerId){
linkRepo.findByOwnerUserIdAndPeerUserId(userId,peerId).ifPresent(linkRepo::delete);
linkRepo.findByOwnerUserIdAndPeerUserId(peerId,userId).ifPresent(linkRepo::delete);}

public List<User> getFriends(Long userId){
return linkRepo.findByOwnerUserId(userId).stream().map(l->userRepo.findById(l.getPeerUserId())).filter(Optional::isPresent).map(Optional::get).toList();}}
