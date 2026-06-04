package com.webme.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiServiceTest {

    @Mock
    private WebClient aiWebClient;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private AiConfig.AiProperties aiProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private AiService aiService;

    @BeforeEach
    void setUp() {
        aiProperties = new AiConfig.AiProperties();
        aiProperties.setEnabled(false);
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);
    }

    // ---- Fallback behavior when AI is disabled ----

    @Test
    void generateSmartReplies_whenDisabled_returnsFallbackForGreeting() {
        List<String> replies = aiService.generateSmartReplies("Hello there");

        assertNotNull(replies);
        assertFalse(replies.isEmpty());
        assertTrue(replies.stream().anyMatch(r -> r.contains("你好") || r.contains("嗨")),
                "Fallback for greeting should contain greeting replies");
    }

    @Test
    void generateSmartReplies_whenDisabled_returnsFallbackForThanks() {
        List<String> replies = aiService.generateSmartReplies("Thank you so much");

        assertNotNull(replies);
        assertFalse(replies.isEmpty());
        assertTrue(replies.stream().anyMatch(r -> r.contains("不客气") || r.contains("随时")),
                "Fallback for thanks should contain courtesy replies");
    }

    @Test
    void generateSmartReplies_whenDisabled_returnsFallbackForQuestion() {
        List<String> replies = aiService.generateSmartReplies("What time is it?");

        assertNotNull(replies);
        assertFalse(replies.isEmpty());
        assertTrue(replies.stream().anyMatch(r -> r.contains("想") || r.contains("查")),
                "Fallback for question should contain thinking/checking replies");
    }

    @Test
    void generateSmartReplies_whenDisabled_returnsFallbackForBye() {
        List<String> replies = aiService.generateSmartReplies("Goodbye!");

        assertNotNull(replies);
        assertFalse(replies.isEmpty());
        assertTrue(replies.stream().anyMatch(r -> r.contains("再见") || r.contains("再聊")),
                "Fallback for goodbye should contain farewell replies");
    }

    @Test
    void generateSmartReplies_whenDisabled_returnsGenericFallback() {
        List<String> replies = aiService.generateSmartReplies("Random text xyz");

        assertNotNull(replies);
        assertEquals(3, replies.size());
        assertTrue(replies.contains("好的"));
        assertTrue(replies.contains("收到"));
        assertTrue(replies.contains("明白了"));
    }

    @Test
    void summarizeConversation_whenDisabled_returnsFallback_forEmptyMessages() {
        String summary = aiService.summarizeConversation(List.of());

        assertEquals("暂无消息", summary);
    }

    @Test
    void summarizeConversation_whenDisabled_returnsFallback_forFewMessages() {
        String summary = aiService.summarizeConversation(List.of("hello", "how are you"));

        assertEquals("hello | how are you", summary);
    }

    @Test
    void summarizeConversation_whenDisabled_returnsFallback_forManyMessages() {
        List<String> messages = List.of("msg1", "msg2", "msg3", "msg4");
        String summary = aiService.summarizeConversation(messages);

        assertTrue(summary.contains("4"));
        assertTrue(summary.contains("msg4"));
    }

    @Test
    void translateMessage_whenDisabled_returnsFallbackTranslation() {
        String result = aiService.translateMessage("Hello world", "zh");

        assertTrue(result.contains("[翻译至zh]"));
        assertTrue(result.contains("Hello world"));
    }

    @Test
    void checkGrammar_whenDisabled_returnsOriginalText() {
        String input = "This are a test";
        String result = aiService.checkGrammar(input);

        assertEquals(input, result,
                "Grammar check fallback should return original text unchanged");
    }

    @Test
    void adjustTone_whenDisabled_returnsFallbackWithToneLabel() {
        String result = aiService.adjustTone("Please do this", "formal");

        assertTrue(result.contains("[formal]"));
        assertTrue(result.contains("Please do this"));
    }

    @Test
    void analyzeChatTopics_whenDisabled_returnsFallback() {
        List<String> messages = List.of("hello world", "hello friend", "goodbye world");
        Map<String, Object> result = aiService.analyzeChatTopics(messages);

        assertNotNull(result);
        assertTrue(result.containsKey("topics"));
        assertTrue(result.containsKey("sentiment"));
        assertTrue(result.containsKey("summary"));
        assertEquals("neutral", result.get("sentiment"));
    }

    @Test
    void analyzeChatTopics_whenDisabled_returnsFallback_forEmptyMessages() {
        Map<String, Object> result = aiService.analyzeChatTopics(List.of());

        assertNotNull(result);
        assertTrue(result.containsKey("topics"));
    }

    // ---- Cache key generation uses SHA-256 ----

    @Test
    void generateSmartReplies_whenEnabled_usesSha256ForCacheKey() throws Exception {
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);

        String content = "test message for cache key";
        String expectedCacheKey = "ai-cache:smart:" + sha256Hex(content);

        when(valueOperations.get(expectedCacheKey)).thenReturn("[\"cached reply\"]");

        List<String> result = aiService.generateSmartReplies(content);

        verify(valueOperations).get(expectedCacheKey);
        assertEquals(List.of("cached reply"), result);
    }

    @Test
    void generateSmartReplies_cacheKeyIsNotHashCode() throws Exception {
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);

        String content = "test message for cache key";
        String sha256Key = "ai-cache:smart:" + sha256Hex(content);
        String hashCodeKey = "ai-cache:smart:" + content.hashCode();

        // SHA-256 key should differ from hashCode key
        assertNotEquals(sha256Key, hashCodeKey,
                "SHA-256 cache key should differ from hashCode-based key");

        when(valueOperations.get(sha256Key)).thenReturn("[\"cached\"]");

        aiService.generateSmartReplies(content);

        // Verify SHA-256 key is used, not hashCode key
        verify(valueOperations).get(sha256Key);
        verify(valueOperations, never()).get(hashCodeKey);
    }

    @Test
    void summarizeConversation_whenEnabled_usesSha256ForCacheKey() {
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);

        List<String> messages = List.of("line1", "line2");
        String joined = String.join("\n", messages);
        String expectedCacheKey = "ai-cache:sum:" + sha256Hex(joined);

        when(valueOperations.get(expectedCacheKey)).thenReturn("cached summary");

        String result = aiService.summarizeConversation(messages);

        verify(valueOperations).get(expectedCacheKey);
        assertEquals("cached summary", result);
    }

    @Test
    void translateMessage_whenEnabled_usesSha256ForCacheKey() {
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);

        String content = "translate me";
        String targetLang = "fr";
        String expectedCacheKey = "ai-cache:trans:" + targetLang + ":" + sha256Hex(content);

        when(valueOperations.get(expectedCacheKey)).thenReturn("traduis-moi");

        String result = aiService.translateMessage(content, targetLang);

        verify(valueOperations).get(expectedCacheKey);
        assertEquals("traduis-moi", result);
    }

    @Test
    void checkGrammar_whenEnabled_usesSha256ForCacheKey() {
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);

        String content = "check grammar please";
        String expectedCacheKey = "ai-cache:grammar:" + sha256Hex(content);

        when(valueOperations.get(expectedCacheKey)).thenReturn("checked grammar");

        String result = aiService.checkGrammar(content);

        verify(valueOperations).get(expectedCacheKey);
        assertEquals("checked grammar", result);
    }

    @Test
    void adjustTone_whenEnabled_usesSha256ForCacheKey() {
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);

        String content = "adjust my tone";
        String tone = "casual";
        String expectedCacheKey = "ai-cache:tone:" + tone + ":" + sha256Hex(content);

        when(valueOperations.get(expectedCacheKey)).thenReturn("adjusted tone");

        String result = aiService.adjustTone(content, tone);

        verify(valueOperations).get(expectedCacheKey);
        assertEquals("adjusted tone", result);
    }

    @Test
    void cacheKey_prefixIsCorrect() {
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);

        String content = "prefix test";
        String expectedPrefix = "ai-cache:smart:";

        when(valueOperations.get(startsWith(expectedPrefix))).thenReturn("[\"reply\"]");

        aiService.generateSmartReplies(content);

        verify(valueOperations).get(argThat((String key) -> key.startsWith(expectedPrefix)));
    }

    @Test
    void cacheKey_isSha256HexFormat() {
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);

        String content = "format test";
        String expectedHash = sha256Hex(content);

        // SHA-256 hex is always 64 lowercase hex characters
        assertEquals(64, expectedHash.length(), "SHA-256 hex should be 64 characters");
        assertTrue(expectedHash.matches("[0-9a-f]{64}"),
                "SHA-256 hex should be lowercase hex characters");
    }

    @Test
    void cacheHit_returnsCachedValue() {
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiService = new AiService(aiWebClient, aiProperties, redisTemplate, objectMapper);

        String content = "ttl test";
        when(valueOperations.get(anyString())).thenReturn("[\"cached\"]");

        List<String> result = aiService.generateSmartReplies(content);

        assertEquals(List.of("cached"), result);
        // Should not have called WebClient since cache hit
        verifyNoInteractions(aiWebClient);
    }

    // ---- Disabled AI does not invoke WebClient ----

    @Test
    void generateSmartReplies_whenDisabled_doesNotCallWebClient() {
        aiService.generateSmartReplies("test");

        verifyNoInteractions(aiWebClient);
    }

    @Test
    void summarizeConversation_whenDisabled_doesNotCallWebClient() {
        aiService.summarizeConversation(List.of("msg"));

        verifyNoInteractions(aiWebClient);
    }

    @Test
    void translateMessage_whenDisabled_doesNotCallWebClient() {
        aiService.translateMessage("text", "en");

        verifyNoInteractions(aiWebClient);
    }

    @Test
    void checkGrammar_whenDisabled_doesNotCallWebClient() {
        aiService.checkGrammar("text");

        verifyNoInteractions(aiWebClient);
    }

    @Test
    void adjustTone_whenDisabled_doesNotCallWebClient() {
        aiService.adjustTone("text", "formal");

        verifyNoInteractions(aiWebClient);
    }

    @Test
    void analyzeChatTopics_whenDisabled_doesNotCallWebClient() {
        aiService.analyzeChatTopics(List.of("msg"));

        verifyNoInteractions(aiWebClient);
    }

    // ---- Helper ----

    private static String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
