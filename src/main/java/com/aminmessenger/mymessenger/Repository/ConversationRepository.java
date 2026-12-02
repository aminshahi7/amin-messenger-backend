package com.aminmessenger.mymessenger.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.aminmessenger.mymessenger.Entity.Conversation;

public interface ConversationRepository extends JpaRepository<Conversation, Long>{

    List<Conversation> findByUser_EmailOrContact_Email(String userEmail, String contactEmail);

    @Query("""
            SELECT c FROM Conversation c
            WHERE (c.user.id = :firstUserId AND c.contact.id = :secondUserId)
               OR (c.user.id = :secondUserId AND c.contact.id = :firstUserId)
            """)
    Optional<Conversation> findBetweenUsers(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId);

    boolean existsByIdAndUser_EmailOrIdAndContact_Email(
            Long userConversationId,
            String userEmail,
            Long contactConversationId,
            String contactEmail);
}
