package com.webme.friend;

import com.webme.friend.dto.*;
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
private final UserRepository userRepo;
public FriendController(FriendService f,UserRepository u){friendService=f;userRepo=u;}

@GetMapping
public ResponseEntity<?>getFriends(@AuthenticationPrincipal User me){return ResponseEntity.ok(friendService.getFriends(me.getId()));}

@PostMapping("/invite")
public ResponseEntity<?>invite(@AuthenticationPrincipal User me,@RequestBody FriendInviteRequest req){
Long peerId=req.getPeerId();
if(peerId==null&&req.getUsername()!=null){peerId=userRepo.findByUsername(req.getUsername()).map(User::getId).orElse(null);}
if(peerId==null)return ResponseEntity.badRequest().body("User not found");
friendService.sendInvite(me.getId(),peerId);return ResponseEntity.ok().build();}

@PostMapping("/requests/accept")
public ResponseEntity<?>accept(@AuthenticationPrincipal User me,@RequestBody AcceptFriendRequest req){
friendService.acceptRequest(req.getRequestId(),me.getId());return ResponseEntity.ok().build();}}