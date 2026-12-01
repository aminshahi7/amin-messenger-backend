package com.aminmessenger.mymessenger.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration 
@EnableWebSocketMessageBroker 
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(
            MessageBrokerRegistry config) {

        System.out.println("Hello");
        // Für Nachrichten an Empfänger
        config.enableSimpleBroker("/topic");

        // Für Nachrichten vom Client an Spring Boot
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(
            StompEndpointRegistry registry) {

        System.out.println("Hello");
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("http://localhost:3000");
    }
}
