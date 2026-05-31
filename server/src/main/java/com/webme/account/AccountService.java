package com.webme.account;

import com.webme.account.dto.*;
import com.webme.friend.FriendLinkRepository;
import com.webme.group.GroupMemberRepository;
import com.webme.user.User;
import com.webme.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AccountService{
private final UserRepository userRepo;private final FriendLinkRepository friendRepo;
private final GroupMemberRepository groupRepo;private final PasswordEncoder encoder;

public AccountService(UserRepository u,FriendLinkRepository f,GroupMemberRepository g,PasswordEncoder e){userRepo=u;friendRepo=f;groupRepo=g;encoder=e;}

public MeProfileDto getProfile(Long userId){
User u=userRepo.findById(userId).orElseThrow();
MeProfileDto d=new MeProfileDto();d.setId(u.getId());d.setUsername(u.getUsername());d.setRole(u.getRole().name());
d.setAvatarUrl(u.getAvatarUrl());d.setBio(u.getBio());d.setStatusMessage(u.getStatusMessage());
d.setFriendCount(friendRepo.countByOwnerUserId(userId));d.setGroupCount(groupRepo.countByUserId(userId));return d;}

public MyStatsDto getStats(Long userId){
MyStatsDto d=new MyStatsDto();
d.setFriendCount(friendRepo.countByOwnerUserId(userId));d.setGroupCount(groupRepo.countByUserId(userId));return d;}

public void changePassword(Long userId,ChangePasswordRequest req){
User u=userRepo.findById(userId).orElseThrow();
if(!encoder.matches(req.getCurrentPassword(),u.getPasswordHash()))throw new IllegalArgumentException("Wrong password");
u.setPasswordHash(encoder.encode(req.getNewPassword()));userRepo.save(u);}}