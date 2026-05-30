package com.webme.message;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("SELECT m FROM ChatMessage m WHERE m.type = 'PRIVATE' AND "
            + "((m.fromUserId = :u1 AND m.toUserId = :u2) OR (m.fromUserId = :u2 AND m.toUserId = :u1)) "
            + "AND m.id < :beforeId ORDER BY m.id DESC")
    List<ChatMessage> findPrivateBefore(
            @Param("u1") Long u1,
            @Param("u2") Long u2,
            @Param("beforeId") Long beforeId,
            Pageable pageable);

    @Query("SELECT m FROM ChatMessage m WHERE m.type = 'PRIVATE' AND "
            + "((m.fromUserId = :u1 AND m.toUserId = :u2) OR (m.fromUserId = :u2 AND m.toUserId = :u1)) "
            + "ORDER BY m.id DESC")
    List<ChatMessage> findPrivateLatest(
            @Param("u1") Long u1,
            @Param("u2") Long u2,
            Pageable pageable);

    @Query("SELECT m FROM ChatMessage m WHERE m.type = 'GROUP' AND m.groupId = :groupId "
            + "AND m.id < :beforeId ORDER BY m.id DESC")
    List<ChatMessage> findGroupBefore(
            @Param("groupId") Long groupId,
            @Param("beforeId") Long beforeId,
            Pageable pageable);

    @Query("SELECT m FROM ChatMessage m WHERE m.type = 'GROUP' AND m.groupId = :groupId ORDER BY m.id DESC")
    List<ChatMessage> findGroupLatest(
            @Param("groupId") Long groupId,
            Pageable pageable);

    Optional<ChatMessage> findByFromUserIdAndClientMsgId(Long fromUserId, String clientMsgId);
}
