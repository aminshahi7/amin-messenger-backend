package com.aminmessenger.mymessenger.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aminmessenger.mymessenger.Entity.Message;

public interface MessageRepository extends JpaRepository<Message, Long>{
    
}
