package com.webme.admin;

import com.webme.user.User;
import com.webme.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserRepository repo;
    public AdminUserController(UserRepository r) { this.repo = r; }
    @GetMapping
    public ResponseEntity<List<User>> list() { return ResponseEntity.ok(repo.findAll()); }
}
