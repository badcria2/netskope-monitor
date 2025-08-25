package com.sura.monitoring.dto;

import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
public class MonitoringDashboard {
    private List<EquipmentStatus> equipments;
    private Map<AlertLevel, Long> alertSummary;
    private LocalDateTime lastUpdate;
    private int totalEquipments;
    private int activeEquipments;
    private int criticalAlerts;

    public MonitoringDashboard() {}

    public MonitoringDashboard(List<EquipmentStatus> equipments, Map<AlertLevel, Long> alertSummary,
                               LocalDateTime lastUpdate, int totalEquipments, int activeEquipments,
                               int criticalAlerts) {
        this.equipments = equipments;
        this.alertSummary = alertSummary;
        this.lastUpdate = lastUpdate;
        this.totalEquipments = totalEquipments;
        this.activeEquipments = activeEquipments;
        this.criticalAlerts = criticalAlerts;
    }

    // Getters and Setters
    public List<EquipmentStatus> getEquipments() { return equipments; }
    public void setEquipments(List<EquipmentStatus> equipments) { this.equipments = equipments; }

    public Map<AlertLevel, Long> getAlertSummary() { return alertSummary; }
    public void setAlertSummary(Map<AlertLevel, Long> alertSummary) { this.alertSummary = alertSummary; }

    public LocalDateTime getLastUpdate() { return lastUpdate; }
    public void setLastUpdate(LocalDateTime lastUpdate) { this.lastUpdate = lastUpdate; }

    public int getTotalEquipments() { return totalEquipments; }
    public void setTotalEquipments(int totalEquipments) { this.totalEquipments = totalEquipments; }

    public int getActiveEquipments() { return activeEquipments; }
    public void setActiveEquipments(int activeEquipments) { this.activeEquipments = activeEquipments; }

    public int getCriticalAlerts() { return criticalAlerts; }
    public void setCriticalAlerts(int criticalAlerts) { this.criticalAlerts = criticalAlerts; }
}