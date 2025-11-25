package com.sevenbricksoms.config;

import com.sevenbricksoms.service.web.webclassmanagerrelation.WebClassManagerRelationService;
import com.sevenbricksoms.service.web.webclassuserrelation.WebClassUserRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class WebSocketEventListener {

    @Autowired
    private WebClassManagerRelationService webClassManagerRelationService;

    @Autowired
    private WebClassUserRelationService webClassUserRelationService;
/*
    private static final List<String> connectedSessions = new ArrayList<>();

    private static SimpMessageSendingOperations messagingTemplate = null;
    private static final AtomicInteger activeSessions = new AtomicInteger(0);

    public WebSocketEventListener(SimpMessageSendingOperations messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        log.debug("=======================================================================");
        log.debug(" handleWebSocketConnectListener SessionConnectedEvent  1   :"+ event);
        log.debug(" handleWebSocketConnectListener SessionConnectedEvent  2   :"+ event.getMessage().getHeaders().get("simpSessionId"));

        connectedSessions.add(String.valueOf(event.getMessage().getHeaders().get("simpSessionId")));

        activeSessions.incrementAndGet();
        log.debug(" handleWebSocketDisconnectListener activeSessions  :"+ activeSessions.get());
        log.debug("=======================================================================");
        broadcastActiveSessions();
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        log.debug("=======================================================================");
        log.debug(" handleWebSocketDisconnectListener SessionConnectedEvent  :"+ event);
        activeSessions.decrementAndGet();
        log.debug(" handleWebSocketDisconnectListener activeSessions  :"+ activeSessions.get());
        String sessionId = event.getSessionId(); // 종료된 세션의 ID
        connectedSessions.remove(sessionId);
        log.debug(" handleWebSocketDisconnectListener sessionId  :"+sessionId);
        log.debug("=======================================================================");

        broadcastActiveSessions();
    }

    public static void broadcastActiveSessions() {
        log.debug("=======================================================================");
        log.debug("messagingTemplate   :" + messagingTemplate);
        log.debug("connectedSessions List    :" + getConnectedSessions());
        log.debug("=======================================================================");
        messagingTemplate.convertAndSend("/topic/activeSessions", activeSessions.get());
    }

    public static List<String> getConnectedSessions() {
        return connectedSessions;
    }
    */
}

