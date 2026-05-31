package com.webme.ai;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class AiService {

    // Smart reply suggestions based on message content
    public List<String> generateSmartReplies(String messageContent) {
        List<String> replies = new ArrayList<>();
        String lower = messageContent.toLowerCase();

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

    // Message summarization (simple extractive)
    public String summarizeConversation(List<String> messages) {
        if (messages.isEmpty()) return "暂无消息";
        if (messages.size() <= 3) return String.join(" | ", messages);
        return "共 " + messages.size() + " 条消息。最近: " + messages.get(messages.size() - 1);
    }

    // Translate message (stub - returns original with note)
    public String translateMessage(String content, String targetLang) {
        return "[翻译至" + targetLang + "] " + content;
    }

    // Chat topic analysis
    public Map<String, Object> analyzeChatTopics(List<String> messages) {
        Map<String, Integer> wordFreq = new HashMap<>();
        for (String msg : messages) {
            for (String word : msg.split("\\s+")) {
                if (word.length() > 1) {
                    wordFreq.merge(word, 1, Integer::sum);
                }
            }
        }
        List<Map.Entry<String, Integer>> sorted = wordFreq.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("topTopics", sorted.stream().map(e -> Map.of("word", e.getKey(), "count", e.getValue())).toList());
        result.put("totalMessages", messages.size());
        return result;
    }
}
