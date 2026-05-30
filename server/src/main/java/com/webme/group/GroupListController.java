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
return ResponseEntity.ok(groupService.getMembers(id));}}