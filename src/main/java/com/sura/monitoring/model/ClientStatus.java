
// src/main/java/com/sura/monitoring/model/ClientStatus.java
package com.sura.monitoring.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ClientStatus {
    @JsonProperty("data")
    private List<Equipment> data;

    @JsonProperty("total")
    private Integer total;

    @JsonProperty("success")
    private Boolean success;

    public ClientStatus() {}

    public List<Equipment> getData() { return data; }
    public void setData(List<Equipment> data) { this.data = data; }

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }

    public Boolean getSuccess() { return success; }
    public void setSuccess(Boolean success) { this.success = success; }
}
