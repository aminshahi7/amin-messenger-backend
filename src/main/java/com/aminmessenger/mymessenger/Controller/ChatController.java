package com.aminmessenger.mymessenger.Controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import com.aminmessenger.mymessenger.Entity.Message;
import com.aminmessenger.mymessenger.Repository.MessageRepository;

@Controller 
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(
            SimpMessagingTemplate messagingTemplate) {

        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/test")
    public void receiveMessage(@Payload String message) {

        System.out.println("Nachricht empfangen: " + message);

        messagingTemplate.convertAndSend(
            "/topic/test",
            message
        );
    }
}
