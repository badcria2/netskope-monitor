package com.sura.monitoring.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentStatus {

    @JsonProperty("_id") // viene del JSON
    private String id;

    // Lo vamos a mapear desde host_info.hostname
    @JsonProperty("host_info")
    private void unpackHostInfo(HostInfo hostInfo) {
        if (hostInfo != null) {
            this.name = hostInfo.getHostname();
            this.version = hostInfo.getOs_version();
        }
    }

    // Lo vamos a mapear desde user_info.username
    @JsonProperty("user_info")
    private void unpackUserInfo(UserInfo userInfo) {
        if (userInfo != null) {
            this.location = userInfo.getUsername(); // opcional: lo usas como "ubicación" o cámbialo
        }
    }

    // Lo vamos a mapear desde last_seen_device_event
    @JsonProperty("last_seen_device_event")
    private void unpackLastSeenDeviceEvent(LastSeenDeviceEvent event) {
        if (event != null) {
            setStatus(event.getStatus());
            setTunnelStatus(event.getEvent());

            //this.status = event.getStatus();
            //this.tunnelStatus = event.getEvent();
            this.lastSeen = LocalDateTime.ofInstant(
                    Instant.ofEpochSecond(event.getTimestamp()),
                    ZoneId.systemDefault()
            );
        }
    } // ===================== CAMPOS ORIGINALES =====================

    private String name;
    private String status;
    private LocalDateTime lastSeen;
    private String location;
    private String version;
    private String ip;
    private String tunnelStatus;

    private AlertLevel alertLevel ;

    public EquipmentStatus() {
    }

    public EquipmentStatus(String id, String name, String status, LocalDateTime lastSeen,
                           String location, String version, String ip, String tunnelStatus) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.lastSeen = lastSeen;
        this.location = location;
        this.version = version;
        this.ip = ip;
        this.tunnelStatus = tunnelStatus;
        this.alertLevel = determineAlertLevel();
    }

    private AlertLevel determineAlertLevel() {
        if ("uninstalled".equalsIgnoreCase(status) ||
                "disabled".equalsIgnoreCase(status) ||
                "tunnel_down".equalsIgnoreCase(tunnelStatus)) {
            return AlertLevel.CRITICAL;
        } else if ("warning".equalsIgnoreCase(status)) {
            return AlertLevel.WARNING;
        } else if ("active".equalsIgnoreCase(status) || "online".equalsIgnoreCase(status)) {
            return AlertLevel.OK;
        }
        return AlertLevel.UNKNOWN;
    }

    public boolean requiresAlert() {
        return alertLevel == AlertLevel.CRITICAL;
    }

    // ===================== GETTERS & SETTERS ORIGINALES =====================

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.alertLevel = determineAlertLevel();
    }

    public LocalDateTime getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(LocalDateTime lastSeen) {
        this.lastSeen = lastSeen;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getTunnelStatus() {
        return tunnelStatus;
    }

    public void setTunnelStatus(String tunnelStatus) {
        this.tunnelStatus = tunnelStatus;
        this.alertLevel = determineAlertLevel();
    }

    public AlertLevel getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(AlertLevel alertLevel) {
        this.alertLevel = alertLevel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EquipmentStatus that = (EquipmentStatus) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(status, that.status) &&
                Objects.equals(tunnelStatus, that.tunnelStatus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, status, tunnelStatus);
    }
}


