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
}
