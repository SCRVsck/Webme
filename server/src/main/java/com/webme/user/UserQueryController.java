package com.webme.user;

import com.webme.account.AccountService;
import com.webme.account.dto.MeProfileDto;
import com.webme.presence.PresenceService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserQueryController {
    private final UserRepository userRepo;
    private final PresenceService presence;
    private final AccountService accountService;
    public UserQueryController(UserRepository u, PresenceService p, AccountService a) { userRepo = u; presence = p; accountService = a; }

    @GetMapping
    public ResponseEntity<List<UserInfoDto>> list() {
        return ResponseEntity.ok(userRepo.findAll().stream().map(u -> new UserInfoDto(u.getId(), u.getUsername(), u.getAvatarUrl(), presence.isOnline(u.getId()))).toList());
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserInfoDto>> search(@RequestParam("q") String q, @RequestParam(defaultValue = "0") Long excludeId) {
        return ResponseEntity.ok(userRepo.searchByUsernameFragment(q, excludeId, PageRequest.of(0, 20))
            .stream().map(u -> new UserInfoDto(u.getId(), u.getUsername(), u.getAvatarUrl(), presence.isOnline(u.getId()))).toList());
    }

    @GetMapping("/{id}/profile")
    public ResponseEntity<MeProfileDto> profile(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getProfile(id));
    }
}
