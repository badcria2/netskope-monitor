package com.sura.monitoring.service;


import com.sura.monitoring.client.SuraApiClient;
import com.sura.monitoring.client.TeamsNotification;
import com.sura.monitoring.client.TeamsWebhookClient;
import com.sura.monitoring.dto.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@ApplicationScoped
public class MonitoringService {

    private static final Logger LOG = Logger.getLogger(MonitoringService.class);

    @Inject
    @RestClient
    SuraApiClient suraApiClient;

    @Inject
    @RestClient
    TeamsWebhookClient teamsWebhookClient;
    @ConfigProperty(name = "api.sura.token")
    String apiToken;
    @Inject
    WebSocketService webSocketService;

    private final Map<String, EquipmentStatus> lastKnownStatus = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> lastAlertSent = new ConcurrentHashMap<>();
    private volatile MonitoringDashboard currentDashboard;

    @Scheduled(every = "{monitoring.poll.interval}")
    public void pollEquipmentStatus() {
        try {
            LOG.info("Polling equipment status from Sura API");
            ClientStatusResponse currentStatus = fetchEquipmentStatus();

            // Check for status changes and alerts
            checkForAlerts(currentStatus.getResult());

            // Update dashboard
            updateDashboard(currentStatus.getResult());

            // Send real-time updates via WebSocket
            webSocketService.broadcastUpdate(currentDashboard);

            LOG.info("Successfully updated equipment status for {} devices" + currentStatus.getResult().size());

        } catch (Exception e) {
            LOG.error("Error polling equipment status", e);
        }
    }

    public ClientStatusResponse fetchEquipmentStatus() {
        String query = "status in ['disconnected', 'uninstalled', 'Disabled'] or event eq 'Tunnel down'";
        LOG.infof("Consultando la API de Netskope con la query: %s", query);
        try {
            ClientStatusResponse response = suraApiClient.getClientStatus(apiToken, query, 1000);
            LOG.infof("Se encontraron %d clientes que coinciden con los criterios.",
                    response != null ? response.getResult().size() : 0);
            return response;
        } catch (Exception e) {
            LOG.error("Failed to fetch equipment status from API", e);
            return new ClientStatusResponse();
        }
    }

    private void checkForAlerts(List<EquipmentStatus> currentStatus) {
        if (currentStatus == null || currentStatus.isEmpty()) {
            LOG.warn("No equipment status received from API");
            return;
        }
        currentStatus.stream()
                .peek(equipment -> LOG.info("Evaluando equipo: {} - Status: {}" +
                        equipment.getId() +  equipment.getStatus()))
                .filter(EquipmentStatus::requiresAlert)
                .forEach(equipment -> {
                    String equipmentId = equipment.getId();
                    EquipmentStatus lastStatus = lastKnownStatus.get(equipmentId);

                    LOG.info("SI ESTA INTENTANDO ENVIAR ALERTAS para: {}"+ equipmentId);
                    LOG.info("Equipment actual: {} - lastStatus: {}"+
                            equipment.getStatus()+
                            lastStatus != null ? lastStatus.getStatus() : "null");  // 👈 AGREGAR

                    if (shouldSendAlert(equipment, lastStatus)) {
                        LOG.info("ENVIANDO ALERTA PARA: {}" + equipmentId);  // 👈 AGREGAR
                        sendTeamsAlert(equipment);
                        lastAlertSent.put(equipmentId, LocalDateTime.now());
                    } else {
                        LOG.info("NO se envía alerta para: {} - Razón en shouldSendAlert"+ equipmentId);  // 👈 AGREGAR
                    }
                    lastKnownStatus.put(equipmentId, equipment);
                });
    }

    private boolean shouldSendAlert(EquipmentStatus current, EquipmentStatus last) {
        // Send alert if:
        // 1. It's a new equipment (first time seeing it)
        // 2. Status changed to critical
        // 3. It's been more than 1 hour since last alert for same equipment

        if (last == null) {
            return true; // New equipment with critical status
        }

        if (!current.equals(last)) {
            return true; // Status changed
        }

        LocalDateTime lastAlert = lastAlertSent.get(current.getId());
        if (lastAlert == null) {
            return true; // No previous alert
        }

        return lastAlert.plusHours(1).isBefore(LocalDateTime.now()); // Rate limiting
    }

    private void sendTeamsAlert(EquipmentStatus equipment) {
        try {
            LOG.info("Sending Teams alert for equipment: {}"+ equipment.getName());

            String alertColor = determineAlertColor(equipment);
            String title = "🚨 Equipment Alert - " + equipment.getName();
            String description = buildAlertDescription(equipment);

            TeamsNotification notification = new TeamsNotification(title, description, alertColor);

            // Add detailed section
            List<TeamsNotification.Fact> facts = Arrays.asList(
                    new TeamsNotification.Fact("Equipment", equipment.getName()),
                    new TeamsNotification.Fact("Status", equipment.getStatus()),
                    new TeamsNotification.Fact("Tunnel Status", equipment.getTunnelStatus()),
                    new TeamsNotification.Fact("Location", equipment.getLocation()),
                    new TeamsNotification.Fact("IP Address", equipment.getIp()),
                    new TeamsNotification.Fact("Last Seen",
                            equipment.getLastSeen() != null ?
                                    equipment.getLastSeen().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) :
                                    "Unknown"),
                    new TeamsNotification.Fact("Alert Time",
                            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
            );

            TeamsNotification.Section section = new TeamsNotification.Section(
                    "Equipment Details",
                    "Critical status detected",
                    facts
            );

            notification.setSections(Collections.singletonList(section));

            teamsWebhookClient.sendNotification(notification);
            LOG.info("Teams alert sent successfully for equipment: {}"+ equipment.getName());

        } catch (Exception e) {
            LOG.error("Failed to send Teams alert for equipment: " + equipment.getName(), e);
        }
    }

    private String determineAlertColor(EquipmentStatus equipment) {
        switch (equipment.getAlertLevel()) {
            case CRITICAL: return "FF0000"; // Red
            case WARNING: return "FFA500";  // Orange
            case OK: return "00FF00";       // Green
            default: return "808080";       // Gray
        }
    }

    private String buildAlertDescription(EquipmentStatus equipment) {
        StringBuilder desc = new StringBuilder();
        desc.append("**Critical status detected for equipment: ").append(equipment.getName()).append("**\n\n");

        if ("uninstalled".equalsIgnoreCase(equipment.getStatus())) {
            desc.append("⚠️ **Equipment has been UNINSTALLED**\n");
        }
        if ("disabled".equalsIgnoreCase(equipment.getStatus())) {
            desc.append("⚠️ **Equipment has been DISABLED**\n");
        }
        if ("tunnel_down".equalsIgnoreCase(equipment.getTunnelStatus())) {
            desc.append("⚠️ **Tunnel is DOWN**\n");
        }

        desc.append("\n**Immediate action required!**");
        return desc.toString();
    }

    private void updateDashboard(List<EquipmentStatus> equipments) {
        Map<AlertLevel, Long> alertSummary = equipments.stream()
                .collect(Collectors.groupingBy(
                        e -> Objects.requireNonNullElse(e.getAlertLevel(), AlertLevel.UNKNOWN),
                        Collectors.counting()
                ));


        int totalEquipments = equipments.size();
        int activeEquipments = (int) equipments.stream()
                .filter(e -> AlertLevel.OK.equals(e.getAlertLevel()))
                .count();
        int criticalAlerts = (int) equipments.stream()
                .filter(e -> AlertLevel.CRITICAL.equals(e.getAlertLevel()))
                .count();

        currentDashboard = new MonitoringDashboard(
                equipments,
                alertSummary,
                LocalDateTime.now(),
                totalEquipments,
                activeEquipments,
                criticalAlerts
        );
    }

    public MonitoringDashboard getCurrentDashboard() {
        if (currentDashboard == null) {
            // Initialize with empty dashboard
            updateDashboard(new ArrayList<>());
        }
        return currentDashboard;
    }

    public List<EquipmentStatus> getEquipmentsByStatus(String status) {
        if (currentDashboard == null) {
            return new ArrayList<>();
        }

        return currentDashboard.getEquipments().stream()
                .filter(e -> status.equalsIgnoreCase(e.getStatus()))
                .collect(Collectors.toList());
    }

    public List<EquipmentStatus> getEquipmentsByAlertLevel(AlertLevel alertLevel) {
        if (currentDashboard == null) {
            return new ArrayList<>();
        }

        return currentDashboard.getEquipments().stream()
                .filter(e -> alertLevel.equals(e.getAlertLevel()))
                .collect(Collectors.toList());
    }
}
