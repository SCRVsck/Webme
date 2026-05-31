package com.webme.moment;

import com.webme.user.User;
import com.webme.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/moments")
public class MomentController {
    private final MomentService service;
    private final UserRepository userRepo;
    public MomentController(MomentService s, UserRepository u) { service = s; userRepo = u; }
    @PostMapping
    public ResponseEntity<?> create(@AuthenticationPrincipal User me, @RequestBody Map<String, String> body) {
        Moment m = service.createMoment(me.getId(), body.get("content"), body.get("images"), body.getOrDefault("privacy", "FRIENDS"));
        return ResponseEntity.ok(Map.of("id", m.getId()));
    }
    @GetMapping
    public ResponseEntity<?> feed(@AuthenticationPrincipal User me, @RequestParam(defaultValue = "20") int limit) {
        List<Moment> moments = service.getFeed(me.getId(), limit);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Moment m : moments) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", m.getId()); item.put("userId", m.getUserId()); item.put("content", m.getContent());
            item.put("privacy", m.getPrivacy()); item.put("createdAt", m.getCreatedAt() != null ? m.getCreatedAt().toString() : "");
            item.put("images", m.getImages() != null ? m.getImagesAsList() : List.of());
            item.put("likeCount", service.getLikeCount(m.getId())); item.put("isLiked", service.isLiked(m.getId(), me.getId()));
            item.put("commentCount", service.getCommentCount(m.getId()));
            userRepo.findById(m.getUserId()).ifPresent(u -> { item.put("username", u.getUsername()); item.put("avatarUrl", u.getAvatarUrl()); });
            result.add(item);
        }
        return ResponseEntity.ok(result);
    }
    @PostMapping("/{id}/like")
    public ResponseEntity<?> like(@AuthenticationPrincipal User me, @PathVariable Long id) {
        return ResponseEntity.ok(Map.of("liked", service.toggleLike(id, me.getId())));
    }
    @PostMapping("/{id}/comments")
    public ResponseEntity<?> comment(@AuthenticationPrincipal User me, @PathVariable Long id, @RequestBody Map<String, Object> body) {
        MomentComment c = service.addComment(id, me.getId(), body.get("content").toString(), null);
        return ResponseEntity.ok(Map.of("id", c.getId()));
    }
    @GetMapping("/{id}/comments")
    public ResponseEntity<?> getComments(@PathVariable Long id) { return ResponseEntity.ok(service.getComments(id)); }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@AuthenticationPrincipal User me, @PathVariable Long id) { service.deleteMoment(id, me.getId()); return ResponseEntity.ok().build(); }
}
