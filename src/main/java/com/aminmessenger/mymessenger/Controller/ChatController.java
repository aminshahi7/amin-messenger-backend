package com.aminmessenger.mymessenger.Controller;

import java.security.Principal;
import java.util.List;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aminmessenger.mymessenger.Service.ChatService;
import com.aminmessenger.mymessenger.dto.ChatMessageRequestDto;
import com.aminmessenger.mymessenger.dto.ChatMessageResponseDto;
import com.aminmessenger.mymessenger.dto.ConversationResponseDto;
import com.aminmessenger.mymessenger.dto.ConversationSummaryResponseDto;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/chat")
@Validated
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(ChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping("/conversations/{contactId}")
    public ConversationResponseDto getOrCreateConversation(
            @PathVariable Long contactId, Principal principal) {
        return chatService.getOrCreateConversation(principal.getName(), contactId);
    }

    @GetMapping("/conversations")
    public List<ConversationSummaryResponseDto> getConversations(Principal principal) {
        return chatService.getConversations(principal.getName());
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public List<ChatMessageResponseDto> getMessages(
            @PathVariable Long conversationId, Principal principal) {
        return chatService.getMessages(conversationId, principal.getName());
    }

    @PostMapping("/conversations/{conversationId}/read")
    public List<ChatMessageResponseDto> markMessagesRead(
            @PathVariable Long conversationId, Principal principal) {
        List<ChatMessageResponseDto> readMessages =
                chatService.markMessagesRead(conversationId, principal.getName());
        readMessages.forEach(message -> messagingTemplate.convertAndSend(
                "/topic/conversations/" + conversationId, message));
        return readMessages;
    }

    @MessageMapping("/chat/{conversationId}")
    public void receiveMessage(
            @DestinationVariable Long conversationId,
            @Valid @Payload ChatMessageRequestDto request,
            Principal principal) {
        if (principal == null) {
            throw new AccessDeniedException("Authentication is required");
        }

        ChatMessageResponseDto message = chatService.sendMessage(
                conversationId, principal.getName(), request.content());
        messagingTemplate.convertAndSend(
                "/topic/conversations/" + conversationId, message);
    }
}
