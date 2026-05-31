package com.webme.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {
    private final AdminDashboardService service;
    public AdminDashboardController(AdminDashboardService s) { this.service = s; }

    @GetMapping("/stats")
    public ResponseEntity<?> stats() { return ResponseEntity.ok(service.getStats()); }

    @GetMapping("/friend-graph")
    public ResponseEntity<?> friendGraph() { return ResponseEntity.ok(service.getFriendGraph()); }

    @GetMapping("/group-graph")
    public ResponseEntity<?> groupGraph() { return ResponseEntity.ok(service.getGroupGraph()); }

    @GetMapping("/message-stats")
    public ResponseEntity<?> messageStats(@RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(service.getMessageStats(days));
    }

    @GetMapping("/user-stats")
    public ResponseEntity<?> userStats(@RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(service.getUserStats(days));
    }

    @GetMapping("/ai-analysis")
    public ResponseEntity<?> aiAnalysis() { return ResponseEntity.ok(service.getAiAnalysis()); }
}
