package com.webme.ai;

import com.webme.ai.dto.GrammarCheckRequest;
import com.webme.ai.dto.SmartReplyRequest;
import com.webme.ai.dto.SummarizeRequest;
import com.webme.ai.dto.ToneAdjustRequest;
import com.webme.ai.dto.TranslateRequest;
import com.webme.common.dto.ApiResponse;
import com.webme.user.User;
import jakarta.validation.Valid;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private static final String AI_RATE_KEY_PREFIX = "ai-rate:";
    private static final int AI_RATE_LIMIT = 30;
    private static final int AI_RATE_WINDOW_SECONDS = 60;

    private final AiService service;
    private final StringRedisTemplate redisTemplate;

    public AiController(AiService service, StringRedisTemplate redisTemplate) {
        this.service = service;
        this.redisTemplate = redisTemplate;
    }

    @PostMapping("/smart-reply")
    public ResponseEntity<ApiResponse<List<String>>> smartReply(
            @AuthenticationPrincipal User user, @Valid @RequestBody SmartReplyRequest request) {
        enforceRateLimit(user.getId());
        return ResponseEntity.ok(ApiResponse.success(service.generateSmartReplies(request.getContent())));
    }

    @PostMapping("/summarize")
    public ResponseEntity<ApiResponse<Map<String, String>>> summarize(
            @AuthenticationPrincipal User user, @Valid @RequestBody SummarizeRequest request) {
        enforceRateLimit(user.getId());
        return ResponseEntity.ok(ApiResponse.success(Map.of("summary", service.summarizeConversation(request.getMessages()))));
    }

    @PostMapping("/translate")
    public ResponseEntity<ApiResponse<Map<String, String>>> translate(
            @AuthenticationPrincipal User user, @Valid @RequestBody TranslateRequest request) {
        enforceRateLimit(user.getId());
        return ResponseEntity.ok(ApiResponse.success(Map.of("translation", service.translateMessage(request.getContent(), request.getLang()))));
    }

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<Map<String, Object>>> analyze(
            @AuthenticationPrincipal User user, @Valid @RequestBody SummarizeRequest request) {
        enforceRateLimit(user.getId());
        return ResponseEntity.ok(ApiResponse.success(service.analyzeChatTopics(request.getMessages())));
    }

    @PostMapping("/grammar-check")
    public ResponseEntity<ApiResponse<Map<String, String>>> grammarCheck(
            @AuthenticationPrincipal User user, @Valid @RequestBody GrammarCheckRequest request) {
        enforceRateLimit(user.getId());
        return ResponseEntity.ok(ApiResponse.success(Map.of("corrected", service.checkGrammar(request.getContent()))));
    }

    @PostMapping("/tone-adjust")
    public ResponseEntity<ApiResponse<Map<String, String>>> toneAdjust(
            @AuthenticationPrincipal User user, @Valid @RequestBody ToneAdjustRequest request) {
        enforceRateLimit(user.getId());
        return ResponseEntity.ok(ApiResponse.success(Map.of("adjusted", service.adjustTone(request.getContent(), request.getTone()))));
    }

    private void enforceRateLimit(Long userId) {
        String key = AI_RATE_KEY_PREFIX + userId;
        Long count = redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, Duration.ofSeconds(AI_RATE_WINDOW_SECONDS));
        if (count != null && count > AI_RATE_LIMIT) {
            throw new IllegalStateException("AI rate limit exceeded. Max " + AI_RATE_LIMIT + " requests per minute.");
        }
    }
}
