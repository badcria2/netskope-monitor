package com.sura.monitoring.resource;


import com.sura.monitoring.service.WebSocketService;
import org.jboss.logging.Logger;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;

@ApplicationScoped
@ServerEndpoint("/ws/monitoring")
public class MonitoringWebSocket {

    private static final Logger LOG = Logger.getLogger(MonitoringWebSocket.class);

    @Inject
    WebSocketService webSocketService;

    @OnOpen
    public void onOpen(Session session) {
        LOG.info("WebSocket connection opened: {}"+ session.getId());
        webSocketService.addSession(session);
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        LOG.info("WebSocket connection closed: {} - Reason: {}"+ session.getId()+ closeReason.getReasonPhrase());
        webSocketService.removeSession(session);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        LOG.error("WebSocket error for session: {}", session.getId(), throwable);
        webSocketService.removeSession(session);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        LOG.debug("Received WebSocket message from {}: {}"+ session.getId()+ message);
        // Handle client messages if needed (e.g., ping/pong, subscriptions)
        if ("ping".equals(message)) {
            try {
                session.getAsyncRemote().sendText("pong");
            } catch (Exception e) {
                LOG.warn("Error sending pong response", e);
            }
        }
    }
}
