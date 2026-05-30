package com.webme.account;

import com.webme.account.dto.*;
import com.webme.user.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
public class AccountController{
private final AccountService accountService;
public AccountController(AccountService s){this.accountService=s;}

@GetMapping("/profile")
public ResponseEntity<MeProfileDto>profile(@AuthenticationPrincipal User me){return ResponseEntity.ok(accountService.getProfile(me.getId()));}

@GetMapping("/my-stats")
public ResponseEntity<MyStatsDto>stats(@AuthenticationPrincipal User me){return ResponseEntity.ok(accountService.getStats(me.getId()));}

@PutMapping("/password")
public ResponseEntity<?>changePassword(@AuthenticationPrincipal User me,@Valid @RequestBody ChangePasswordRequest req){
accountService.changePassword(me.getId(),req);return ResponseEntity.ok().build();}}