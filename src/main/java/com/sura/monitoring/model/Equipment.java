package com.sura.monitoring.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Equipment {
    @JsonProperty("client_id")
    private String clientId;

    @JsonProperty("client_name")
    private String clientName;

    @JsonProperty("status")
    private String status;

    @JsonProperty("last_seen")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private String lastSeen;

    @JsonProperty("version")
    private String version;

    @JsonProperty("os")
    private String os;

    // Constructors
    public Equipment() {}

    // Getters and Setters
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLastSeen() { return lastSeen; }
    public void setLastSeen(String lastSeen) { this.lastSeen = lastSeen; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }

    public boolean isProblematic() {
        if (status == null) return false;
        String statusLower = status.toLowerCase();
        return statusLower.contains("uninstalled") ||
                statusLower.contains("disabled") ||
                statusLower.contains("tunnel down");
    }

    @Override
    public String toString() {
        return String.format("Equipment{id='%s', name='%s', status='%s'}",
                clientId, clientName, status);
    }
}
