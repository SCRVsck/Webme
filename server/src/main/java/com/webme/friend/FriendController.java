package com.webme.friend;

import com.webme.friend.dto.*;
import com.webme.presence.PresenceService;
import com.webme.user.User;
import com.webme.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/friends")
public class FriendController{
private final FriendService friendService;
private final FriendRequestRepository requestRepo;
private final UserRepository userRepo;
private final PresenceService presence;

public FriendController(FriendService f,FriendRequestRepository r,UserRepository u,PresenceService p){
friendService=f;requestRepo=r;userRepo=u;presence=p;}

@GetMapping
public ResponseEntity<?>getFriends(@AuthenticationPrincipal User me){
List<FriendDto> friends=friendService.getFriends(me.getId()).stream().map(u->{
FriendDto d=new FriendDto();
d.setId(u.getId());d.setUsername(u.getUsername());d.setAvatarUrl(u.getAvatarUrl());
d.setBio(u.getBio());d.setStatusMessage(u.getStatusMessage());
d.setIsOnline(presence.isOnline(u.getId()));return d;}).toList();
return ResponseEntity.ok(friends);}

@GetMapping("/requests/incoming")
public ResponseEntity<?>getIncomingRequests(@AuthenticationPrincipal User me){
List<IncomingFriendRequestDto> requests=requestRepo.findByToUserId(me.getId()).stream().map(r->{
IncomingFriendRequestDto d=new IncomingFriendRequestDto();
d.setId(r.getId());d.setFromUserId(r.getFromUserId());d.setCreatedAt(r.getCreatedAt());
userRepo.findById(r.getFromUserId()).ifPresent(u->{d.setFromUsername(u.getUsername());d.setFromAvatarUrl(u.getAvatarUrl());});
return d;}).toList();
return ResponseEntity.ok(requests);}

@PostMapping("/invite")
public ResponseEntity<?>invite(@AuthenticationPrincipal User me,@RequestBody FriendInviteRequest req){
Long peerId=req.getPeerId();
if(peerId==null&&req.getUsername()!=null){peerId=userRepo.findByUsername(req.getUsername()).map(User::getId).orElse(null);}
if(peerId==null)return ResponseEntity.badRequest().body("User not found");
friendService.sendInvite(me.getId(),peerId);return ResponseEntity.ok().build();}

@PostMapping("/requests/accept")
public ResponseEntity<?>accept(@AuthenticationPrincipal User me,@RequestBody AcceptFriendRequest req){
friendService.acceptRequest(req.getRequestId(),me.getId());return ResponseEntity.ok().build();}

@PostMapping("/requests/decline")
public ResponseEntity<?>decline(@AuthenticationPrincipal User me,@RequestBody DeclineFriendRequest req){
friendService.declineRequest(req.getRequestId(),me.getId());return ResponseEntity.ok().build();}

@DeleteMapping("/{peerId}")
public ResponseEntity<?>removeFriend(@AuthenticationPrincipal User me,@PathVariable Long peerId){
friendService.removeFriend(me.getId(),peerId);return ResponseEntity.ok().build();}}
