package com.webme.admin;

import com.webme.group.Group;
import com.webme.group.GroupRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/groups")
@PreAuthorize("hasRole('ADMIN')")
public class AdminGroupController {
    private final GroupRepository repo;
    public AdminGroupController(GroupRepository r) { this.repo = r; }
    @GetMapping
    public ResponseEntity<List<Group>> list() { return ResponseEntity.ok(repo.findAll()); }
}
