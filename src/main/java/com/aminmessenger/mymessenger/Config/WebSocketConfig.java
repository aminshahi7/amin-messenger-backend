package com.aminmessenger.mymessenger.Config;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import com.aminmessenger.mymessenger.Service.ChatService;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private static final Pattern CONVERSATION_DESTINATION =
            Pattern.compile("^/(?:topic/conversations|app/chat)/(\\d+)$");

    private final ChatService chatService;

    public WebSocketConfig(ChatService chatService) {
        this.chatService = chatService;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOrigins("https://amin-messenger-frontend.vercel.app");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor =
                        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                if (accessor == null) {
                    throw new AccessDeniedException("Invalid STOMP message");
                }

                StompCommand command = accessor.getCommand();
                if (command == StompCommand.CONNECT
                        || command == StompCommand.SUBSCRIBE
                        || command == StompCommand.SEND) {
                    if (accessor.getUser() == null) {
                        throw new AccessDeniedException("Authentication is required");
                    }
                }

                if (command == StompCommand.SUBSCRIBE || command == StompCommand.SEND) {
                    Matcher matcher = CONVERSATION_DESTINATION.matcher(
                            accessor.getDestination() == null ? "" : accessor.getDestination());
                    if (!matcher.matches()) {
                        throw new AccessDeniedException("Unsupported chat destination");
                    }

                    Long conversationId = Long.valueOf(matcher.group(1));
                    if (!chatService.isParticipant(conversationId, accessor.getUser().getName())) {
                        throw new AccessDeniedException("Not a participant in this conversation");
                    }
                }
                return message;
            }
        });
    }
}
