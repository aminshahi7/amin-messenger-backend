package com.aminmessenger.mymessenger.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.aminmessenger.mymessenger.Entity.Message;

public interface MessageRepository extends JpaRepository<Message, Long>{

    List<Message> findByConversation_IdOrderByCreatedAtAscIdAsc(Long conversationId);

    Optional<Message> findFirstByConversation_IdOrderByCreatedAtDescIdDesc(Long conversationId);

    @Query("""
            SELECT m FROM Message m
            WHERE m.conversation.id = :conversationId
              AND m.sender.email <> :userEmail
              AND m.readAt IS NULL
            ORDER BY m.createdAt ASC, m.id ASC
            """)
    List<Message> findUnreadByConversationAndRecipient(
            @Param("conversationId") Long conversationId,
            @Param("userEmail") String userEmail);

    @Query("""
            SELECT COUNT(m) FROM Message m
            WHERE m.conversation.id = :conversationId
              AND m.sender.email <> :userEmail
              AND m.readAt IS NULL
            """)
    long countUnreadByConversationAndRecipient(
            @Param("conversationId") Long conversationId,
            @Param("userEmail") String userEmail);
}
