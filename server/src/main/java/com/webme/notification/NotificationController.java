package com.webme.notification;

import com.webme.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService s) { this.service = s; }
    @GetMapping
    public ResponseEntity<?> list(@AuthenticationPrincipal User me, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) { return ResponseEntity.ok(service.getNotifications(me.getId(), page, size)); }
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markRead(@PathVariable Long id) { service.markAsRead(id); return ResponseEntity.ok().build(); }
    @PutMapping("/read-all")
    public ResponseEntity<?> markAllRead(@AuthenticationPrincipal User me) { service.markAllAsRead(me.getId()); return ResponseEntity.ok().build(); }
    @GetMapping("/unread-count")
    public ResponseEntity<?> unreadCount(@AuthenticationPrincipal User me) { return ResponseEntity.ok(Map.of("count", service.getUnreadCount(me.getId()))); }
}
