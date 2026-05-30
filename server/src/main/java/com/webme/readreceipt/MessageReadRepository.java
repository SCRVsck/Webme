package com.webme.readreceipt;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageReadRepository extends JpaRepository<MessageRead, Long> {

    List<MessageRead> findByMessageId(Long messageId);

    Optional<MessageRead> findByMessageIdAndUserId(Long messageId, Long userId);

    boolean existsByMessageIdAndUserId(Long messageId, Long userId);

    List<MessageRead> findByMessageIdIn(Collection<Long> messageIds);
}
