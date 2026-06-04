package com.webme.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);
    private static final String CACHE_PREFIX = "ai-cache:";
    private static final long CACHE_TTL_MINUTES = 5;

    private final WebClient aiWebClient;
    private final AiConfig.AiProperties aiProperties;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public AiService(WebClient aiWebClient, AiConfig.AiProperties aiProperties,
                     StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.aiWebClient = aiWebClient;
        this.aiProperties = aiProperties;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public List<String> generateSmartReplies(String content) {
        if (!aiProperties.isEnabled()) return fallbackSmartReplies(content);
        String cacheKey = CACHE_PREFIX + "smart:" + sha256Hex(content);
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            try { return objectMapper.readValue(cached, new TypeReference<>() {}); }
            catch (Exception ignored) { }
        }
        try {
            String prompt = "Generate 3 short contextual reply suggestions for this message. Return ONLY a JSON array of 3 strings, no explanation. Use the same language as the input.\n\nMessage: " + content;
            String response = callLlm(prompt);
            List<String> replies = parseJsonArray(response);
            if (replies != null && !replies.isEmpty()) {
                cacheValue(cacheKey, objectMapper.writeValueAsString(replies));
                return replies;
            }
        } catch (Exception e) {
            log.warn("AI smart-reply failed, falling back: {}", e.getMessage());
        }
        return fallbackSmartReplies(content);
    }

    public String summarizeConversation(List<String> messages) {
        if (!aiProperties.isEnabled() || messages.isEmpty()) return fallbackSummarize(messages);
        String joined = String.join("\n", messages);
        String cacheKey = CACHE_PREFIX + "sum:" + sha256Hex(joined);
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) return cached;
        try {
            String prompt = "Summarize this conversation concisely in the same language. Return only the summary text.\n\n" + joined;
            String result = callLlm(prompt);
            if (result != null && !result.isBlank()) {
                cacheValue(cacheKey, result);
                return result;
            }
        } catch (Exception e) {
            log.warn("AI summarize failed, falling back: {}", e.getMessage());
        }
        return fallbackSummarize(messages);
    }

    public String translateMessage(String content, String targetLang) {
        if (!aiProperties.isEnabled()) return fallbackTranslate(content, targetLang);
        String cacheKey = CACHE_PREFIX + "trans:" + targetLang + ":" + sha256Hex(content);
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) return cached;
        try {
            String prompt = "Translate to " + targetLang + ". Return only the translated text.\n\n" + content;
            String result = callLlm(prompt);
            if (result != null && !result.isBlank()) {
                cacheValue(cacheKey, result);
                return result;
            }
        } catch (Exception e) {
            log.warn("AI translate failed, falling back: {}", e.getMessage());
        }
        return fallbackTranslate(content, targetLang);
    }

    public Map<String, Object> analyzeChatTopics(List<String> messages) {
        if (!aiProperties.isEnabled() || messages.isEmpty()) return fallbackAnalyzeTopics(messages);
        String joined = String.join("\n", messages);
        String cacheKey = CACHE_PREFIX + "topics:" + sha256Hex(joined);
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            try { return objectMapper.readValue(cached, new TypeReference<>() {}); }
            catch (Exception ignored) { }
        }
        try {
            String prompt = "Analyze this conversation. Return JSON: {\"topics\":[up to 5 strings],\"sentiment\":\"positive/neutral/negative\",\"summary\":\"one sentence\"}.\n\n" + joined;
            String response = callLlm(prompt);
            if (response != null) {
                Map<String, Object> result = objectMapper.readValue(response, new TypeReference<>() {});
                cacheValue(cacheKey, objectMapper.writeValueAsString(result));
                return result;
            }
        } catch (Exception e) {
            log.warn("AI topic analysis failed, falling back: {}", e.getMessage());
        }
        return fallbackAnalyzeTopics(messages);
    }

    public String checkGrammar(String content) {
        if (!aiProperties.isEnabled()) return fallbackGrammarCheck(content);
        String cacheKey = CACHE_PREFIX + "grammar:" + sha256Hex(content);
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) return cached;
        try {
            String prompt = "Check and fix grammar/spelling errors. Return ONLY the corrected text. If no errors, return original.\n\n" + content;
            String result = callLlm(prompt);
            if (result != null && !result.isBlank()) {
                cacheValue(cacheKey, result);
                return result;
            }
        } catch (Exception e) {
            log.warn("AI grammar check failed, falling back: {}", e.getMessage());
        }
        return fallbackGrammarCheck(content);
    }

    public String adjustTone(String content, String tone) {
        if (!aiProperties.isEnabled()) return fallbackToneAdjust(content, tone);
        String cacheKey = CACHE_PREFIX + "tone:" + tone + ":" + sha256Hex(content);
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) return cached;
        try {
            String prompt = "Rewrite in a " + tone + " tone. Return ONLY the rewritten text. Keep the same language.\n\n" + content;
            String result = callLlm(prompt);
            if (result != null && !result.isBlank()) {
                cacheValue(cacheKey, result);
                return result;
            }
        } catch (Exception e) {
            log.warn("AI tone adjust failed, falling back: {}", e.getMessage());
        }
        return fallbackToneAdjust(content, tone);
    }

    @Retryable(retryFor = {WebClientResponseException.TooManyRequests.class, WebClientResponseException.ServiceUnavailable.class, WebClientResponseException.BadGateway.class, WebClientResponseException.GatewayTimeout.class}, maxAttempts = 3)
    public String callLlm(String userPrompt) {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("role", "user");
        message.put("content", userPrompt);

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("model", aiProperties.getModel());
        request.put("messages", List.of(message));
        request.put("max_tokens", aiProperties.getMaxTokens());

        log.info("AI request: model={}, prompt_length={}", aiProperties.getModel(), userPrompt.length());

        String responseBody = aiWebClient.post()
                .uri("/chat/completions")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        if (responseBody == null) return null;
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                return choices.get(0).path("message").path("content").asText("").trim();
            }
        } catch (Exception e) {
            log.error("Failed to parse LLM response: {}", e.getMessage());
        }
        return null;
    }

    private List<String> parseJsonArray(String json) {
        try {
            String cleaned = json.strip();
            if (cleaned.startsWith("```")) {
                cleaned = cleaned.replaceAll("^```(?:json)?\\s*", "").replaceAll("\\s*```$", "");
            }
            return objectMapper.readValue(cleaned.trim(), new TypeReference<>() {});
        } catch (Exception e) {
            log.debug("Failed to parse JSON array: {}", json);
            return null;
        }
    }

    private void cacheValue(String key, String value) {
        try {
            redisTemplate.opsForValue().set(key, value, Duration.ofMinutes(CACHE_TTL_MINUTES));
        } catch (Exception e) {
            log.debug("Redis cache write failed: {}", e.getMessage());
        }
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode());
        }
    }

    private List<String> fallbackSmartReplies(String msg) {
        List<String> replies = new ArrayList<>();
        String lower = msg.toLowerCase();

        if (lower.contains("hello") || lower.contains("hi") || lower.contains("你好")) {
            replies.add("你好！");
            replies.add("嗨，有什么事吗？");
            replies.add("你好，最近怎么样？");
        } else if (lower.contains("谢谢") || lower.contains("thank")) {
            replies.add("不客气！");
            replies.add("随时找我");
            replies.add("没关系");
        } else if (lower.contains("?") || lower.contains("？")) {
            replies.add("让我想想...");
            replies.add("好的，我来查一下");
            replies.add("这个问题很好");
        } else if (lower.contains("bye") || lower.contains("再见")) {
            replies.add("再见！");
            replies.add("下次再聊");
            replies.add("保重！");
        } else {
            replies.add("好的");
            replies.add("收到");
            replies.add("明白了");
        }
        return replies;
    }

    private String fallbackSummarize(List<String> messages) {
        if (messages.isEmpty()) {
            return "暂无消息";
        }
        if (messages.size() <= 3) {
            return String.join(" | ", messages);
        }
        return "共 " + messages.size() + " 条消息。最近: " + messages.get(messages.size() - 1);
    }

    private String fallbackTranslate(String content, String lang) {
        return "[翻译至" + lang + "] " + content;
    }

    private Map<String, Object> fallbackAnalyzeTopics(List<String> messages) {
        Map<String, Integer> wordFreq = new HashMap<>();
        for (String msg : messages) {
            for (String word : msg.split("\\s+")) {
                if (word.length() > 1) {
                    wordFreq.merge(word, 1, Integer::sum);
                }
            }
        }

        List<String> topTopics = wordFreq.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("topics", topTopics);
        result.put("sentiment", "neutral");
        result.put("summary", "共 " + messages.size() + " 条消息");
        return result;
    }

    private String fallbackGrammarCheck(String content) {
        return content;
    }

    private String fallbackToneAdjust(String content, String tone) {
        return "[" + tone + "] " + content;
    }
}
