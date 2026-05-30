package com.webme.notification;

import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {
    private final NotificationRepository repo;
    private final SimpMessagingTemplate mt;
    public NotificationService(NotificationRepository r, SimpMessagingTemplate m) { repo = r; mt = m; }
    public void create(Long userId, String type, String title, String content) {
        Notification n = new Notification(); n.setUserId(userId); n.setType(type); n.setTitle(title); n.setContent(content);
        Notification saved = repo.save(n);
        mt.convertAndSend("/topic/notification." + userId, Map.of("id", saved.getId(), "type", type, "title", title, "content", content, "createdAt", saved.getCreatedAt().toString()));
    }
    public List<Notification> getNotifications(Long userId, int page, int size) { return repo.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size)); }
    public void markAsRead(Long id) { repo.findById(id).ifPresent(n -> { n.setRead(true); repo.save(n); }); }
    public void markAllAsRead(Long userId) { List<Notification> unread = repo.findByUserIdAndReadFalse(userId); unread.forEach(n -> n.setRead(true)); repo.saveAll(unread); }
    public long getUnreadCount(Long userId) { return repo.countByUserIdAndReadFalse(userId); }
}
