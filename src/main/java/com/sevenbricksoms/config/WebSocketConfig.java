package com.sevenbricksoms.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Slf4j
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        //registry.enableSimpleBroker("/topic","/video");
        //registry.setApplicationDestinationPrefixes("/app");
        log.debug("=======================================================================");
        log.debug(" WebSocketConfig MessageBrokerRegistry  :"+ registry);
        log.debug("=======================================================================");

        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    // connection을 맺을때 CORS 허용
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        //registry.addEndpoint("/chat","/video-stream").withSockJS();
        log.debug("=======================================================================");
        log.debug(" WebSocketConfig registerStompEndpoints  :"+ registry);
        log.debug("=======================================================================");

        registry.addEndpoint("/chat").withSockJS();
    }
}
