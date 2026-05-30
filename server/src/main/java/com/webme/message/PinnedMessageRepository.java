package com.webme.message;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PinnedMessageRepository extends JpaRepository<PinnedMessage, Long> {

    List<PinnedMessage> findByChatTypeAndChatId(String chatType, Long chatId);

    boolean existsByChatTypeAndChatIdAndMessageId(String chatType, Long chatId, Long messageId);
}
