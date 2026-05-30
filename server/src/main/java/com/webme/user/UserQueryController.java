package com.webme.user;

import com.webme.presence.PresenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserQueryController {
    private final UserRepository userRepo;
    private final PresenceService presence;
    public UserQueryController(UserRepository u, PresenceService p) { userRepo = u; presence = p; }
    @GetMapping
    public ResponseEntity<List<UserInfoDto>> list() {
        return ResponseEntity.ok(userRepo.findAll().stream().map(u -> new UserInfoDto(u.getId(), u.getUsername(), u.getAvatarUrl(), presence.isOnline(u.getId()))).toList());
    }
}
