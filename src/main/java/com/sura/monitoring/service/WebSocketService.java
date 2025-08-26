package com.sura.monitoring.service;

import com.sura.monitoring.dto.MonitoringDashboard;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sura.monitoring.resource.MonitoringWebSocket;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.websocket.Session;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;

@ApplicationScoped
public class WebSocketService {

    private static final Logger LOG = Logger.getLogger(WebSocketService.class);

    private final Set<Session> sessions = ConcurrentHashMap.newKeySet();
    @Inject // ¡Paso Clave! Inyecta el ObjectMapper gestionado por Quarkus
    ObjectMapper objectMapper;

    @Inject
    MonitoringWebSocket monitoringWebSocket;

    public void addSession(Session session) {
        sessions.add(session);
        LOG.info("WebSocket session added. Total sessions: {}"+ sessions.size());
    }

    public void removeSession(Session session) {
        sessions.remove(session);
        LOG.info("WebSocket session removed. Total sessions: {}"+ sessions.size());
    }

    public void broadcastUpdate(MonitoringDashboard dashboard) {
        if (sessions.isEmpty()) {
            return;
        }

        try {
            String message = objectMapper.writeValueAsString(dashboard);
            sessions.removeIf(session -> {
                try {
                    if (session.isOpen()) {
                        session.getAsyncRemote().sendText(message);
                        return false;
                    }
                } catch (Exception e) {
                    LOG.warn("Error sending WebSocket message to session", e);
                }
                return true; // Remove closed/failed sessions
            });
        } catch (Exception e) {
            LOG.error("Error broadcasting dashboard update", e);
        }
    }

    public int getActiveSessionsCount() {
        return sessions.size();
    }
}