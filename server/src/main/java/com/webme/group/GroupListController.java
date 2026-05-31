package com.webme.group;

import com.webme.group.dto.*;
import com.webme.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
public class GroupListController{
private final GroupMembershipService groupService;
public GroupListController(GroupMembershipService s){this.groupService=s;}

@GetMapping
public ResponseEntity<List<GroupSummaryDto>>list(@AuthenticationPrincipal User me,@RequestParam(required=false)String keyword){
return ResponseEntity.ok(groupService.getUserGroups(me.getId(),keyword));}

@PostMapping
public ResponseEntity<?>create(@AuthenticationPrincipal User me,@RequestBody GroupUserCreateRequest req){
Long id=groupService.createGroup(req.getName(),me.getId(),req.getMemberIds());
return ResponseEntity.ok(Map.of("id",id));}

@GetMapping("/{id}/members")
public ResponseEntity<List<GroupMemberViewDto>>members(@PathVariable Long id){
return ResponseEntity.ok(groupService.getMembers(id));}

@PostMapping("/{id}/members")
public ResponseEntity<?>addMember(@AuthenticationPrincipal User me,@PathVariable Long id,@RequestBody AddGroupMemberRequest req){
groupService.addMember(id,me.getId(),req.getUserId());return ResponseEntity.ok().build();}

@DeleteMapping("/{id}/members/{userId}")
public ResponseEntity<?>removeMember(@AuthenticationPrincipal User me,@PathVariable Long id,@PathVariable Long userId){
groupService.removeMember(id,me.getId(),userId);return ResponseEntity.ok().build();}

@DeleteMapping("/{id}")
public ResponseEntity<?>deleteGroup(@AuthenticationPrincipal User me,@PathVariable Long id){
groupService.deleteGroup(id,me.getId());return ResponseEntity.ok().build();}}
