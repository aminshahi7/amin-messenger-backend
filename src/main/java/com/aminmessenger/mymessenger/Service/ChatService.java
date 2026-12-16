package com.aminmessenger.mymessenger.Service;

import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aminmessenger.mymessenger.Entity.Conversation;
import com.aminmessenger.mymessenger.Entity.Message;
import com.aminmessenger.mymessenger.Entity.User;
import com.aminmessenger.mymessenger.Repository.ConversationRepository;
import com.aminmessenger.mymessenger.Repository.MessageRepository;
import com.aminmessenger.mymessenger.Repository.UserRepository;
import com.aminmessenger.mymessenger.dto.ChatMessageResponseDto;
import com.aminmessenger.mymessenger.dto.ConversationResponseDto;
import com.aminmessenger.mymessenger.dto.ConversationSummaryResponseDto;

@Service
public class ChatService {

    private final UserRepository userRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final ObjectProvider<SimpUserRegistry> simpUserRegistryProvider;

    public ChatService(UserRepository userRepository, ConversationRepository conversationRepository,
            MessageRepository messageRepository, ObjectProvider<SimpUserRegistry> simpUserRegistryProvider) {
        this.userRepository = userRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.simpUserRegistryProvider = simpUserRegistryProvider;
    }

    @Transactional
    public ConversationResponseDto getOrCreateConversation(String userEmail, Long contactId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        User contact = userRepository.findById(contactId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));

        if (user.getId().equals(contact.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot start a conversation with yourself");
        }
        if (!userRepository.existsByIdAndContacts_Id(user.getId(), contact.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is not one of your contacts");
        }

        Long firstUserId = Math.min(user.getId(), contact.getId());
        Long secondUserId = Math.max(user.getId(), contact.getId());
        Conversation conversation = conversationRepository.findBetweenUsers(firstUserId, secondUserId)
                .orElseGet(() -> {
                    Conversation created = new Conversation();
                    created.setUser(user.getId().equals(firstUserId) ? user : contact);
                    created.setContact(user.getId().equals(firstUserId) ? contact : user);
                    return conversationRepository.save(created);
                });

        return new ConversationResponseDto(conversation.getId());
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponseDto> getMessages(Long conversationId, String userEmail) {
        requireParticipant(conversationId, userEmail);
        return messageRepository.findByConversation_IdOrderByCreatedAtAscIdAsc(conversationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConversationSummaryResponseDto> getConversations(String userEmail) {
        SimpUserRegistry simpUserRegistry = simpUserRegistryProvider.getObject();
        return conversationRepository.findByUser_EmailOrContact_Email(userEmail, userEmail)
                .stream()
                .map(conversation -> {
                    User contact = conversation.getUser().getEmail().equals(userEmail)
                            ? conversation.getContact()
                            : conversation.getUser();
                    Message lastMessage = messageRepository
                            .findFirstByConversation_IdOrderByCreatedAtDescIdDesc(conversation.getId())
                            .orElse(null);

                    return new ConversationSummaryResponseDto(
                            conversation.getId(),
                            contact.getFirstName(),
                            contact.getEmail(),
                            contact.getProfilePictureUrl(),
                            lastMessage == null ? null : lastMessage.getContent(),
                            lastMessage == null ? null : lastMessage.getCreatedAt(),
                            lastMessage == null ? null : lastMessage.getReadAt(),
                            lastMessage != null && !lastMessage.getSender().getEmail().equals(userEmail),
                            messageRepository.countUnreadByConversationAndRecipient(
                                    conversation.getId(), userEmail),
                            simpUserRegistry.getUser(contact.getEmail()) != null);
                })
                .sorted(Comparator
                        .comparing(
                                ConversationSummaryResponseDto::lastMessageCreatedAt,
                                Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(
                                ConversationSummaryResponseDto::id,
                                Comparator.reverseOrder()))
                .toList();
    }

    @Transactional
    public ChatMessageResponseDto sendMessage(Long conversationId, String senderEmail, String content) {
        Conversation conversation = requireParticipant(conversationId, senderEmail);
        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(content);
        message.setDate(new java.util.Date());

        return toResponse(messageRepository.save(message));
    }

    @Transactional
    public List<ChatMessageResponseDto> markMessagesRead(Long conversationId, String userEmail) {
        requireParticipant(conversationId, userEmail);
        List<Message> unreadMessages =
                messageRepository.findUnreadByConversationAndRecipient(conversationId, userEmail);
        if (unreadMessages.isEmpty()) {
            return List.of();
        }

        java.util.Date readAt = new java.util.Date();
        unreadMessages.forEach(message -> message.setReadAt(readAt));
        return messageRepository.saveAll(unreadMessages).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isParticipant(Long conversationId, String userEmail) {
        return conversationRepository.existsByIdAndUser_EmailOrIdAndContact_Email(
                conversationId, userEmail, conversationId, userEmail);
    }

    private Conversation requireParticipant(Long conversationId, String userEmail) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));

        if (!conversation.getUser().getEmail().equals(userEmail)
                && !conversation.getContact().getEmail().equals(userEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a participant in this conversation");
        }
        return conversation;
    }

    private ChatMessageResponseDto toResponse(Message message) {
        User sender = message.getSender();
        return new ChatMessageResponseDto(
                message.getId(),
                message.getContent(),
                message.getCreatedAt(),
                sender.getId(),
                sender.getEmail(),
                sender.getFirstName(),
                sender.getProfilePictureUrl(),
                message.getReadAt());
    }
}
