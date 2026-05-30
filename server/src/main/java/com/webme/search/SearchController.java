package com.webme.search;

import com.webme.user.User;
import com.webme.user.UserInfoDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    private final SearchService service;
    public SearchController(SearchService s) { this.service = s; }
    @GetMapping
    public ResponseEntity<?> search(@AuthenticationPrincipal User me, @RequestParam String q, @RequestParam(defaultValue = "contacts") String type) {
        return ResponseEntity.ok(service.searchContacts(me.getId(), q));
    }
}
