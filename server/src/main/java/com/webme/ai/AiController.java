package com.webme.ai;

import com.webme.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiService service;
    public AiController(AiService s) { this.service = s; }

    @PostMapping("/smart-reply")
    public ResponseEntity<?> smartReply(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.generateSmartReplies(body.getOrDefault("content", "")));
    }

    @PostMapping("/summarize")
    public ResponseEntity<?> summarize(@RequestBody Map<String, Object> body) {
        var messages = (java.util.List<String>) body.get("messages");
        return ResponseEntity.ok(Map.of("summary", service.summarizeConversation(messages != null ? messages : List.of())));
    }

    @PostMapping("/translate")
    public ResponseEntity<?> translate(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(Map.of("translation", service.translateMessage(body.get("content"), body.getOrDefault("lang", "zh"))));
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyze(@RequestBody Map<String, Object> body) {
        var messages = (java.util.List<String>) body.get("messages");
        return ResponseEntity.ok(service.analyzeChatTopics(messages != null ? messages : List.of()));
    }
}
