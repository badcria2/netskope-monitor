package com.sura.monitoring.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class ClientStatusResponse {
    private List<EquipmentStatus> result;


    @JsonProperty("status")
    private StatusClients status;
    public StatusClients getStatus() {
        return status;
    }

    public void setStatus(StatusClients status) {
        this.status = status;
    }

    public List<EquipmentStatus> getResult() { return result; }
    public void setResult(List<EquipmentStatus> result) { this.result = result; }

}
