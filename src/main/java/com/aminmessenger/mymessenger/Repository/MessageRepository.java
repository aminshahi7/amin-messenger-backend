package com.aminmessenger.mymessenger.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aminmessenger.mymessenger.Entity.Message;

public interface MessageRepository extends JpaRepository<Message, Long>{

    List<Message> findByConversation_IdOrderByCreatedAtAscIdAsc(Long conversationId);

    Optional<Message> findFirstByConversation_IdOrderByCreatedAtDescIdDesc(Long conversationId);
}
