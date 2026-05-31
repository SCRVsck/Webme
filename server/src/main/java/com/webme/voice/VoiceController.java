package com.webme.voice;

import com.webme.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/voice")
public class VoiceController {
    private final VoiceService service;
    public VoiceController(VoiceService s) { this.service = s; }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@AuthenticationPrincipal User me, @RequestParam("file") MultipartFile file) throws IOException {
        var entity = service.uploadVoice(file, me.getId());
        return ResponseEntity.ok(Map.of("id", entity.getId(), "url", "/api/files/" + entity.getId(), "duration", 0));
    }
}
