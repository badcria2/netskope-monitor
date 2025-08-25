package com.sura.monitoring.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HostInfo {
    private String hostname;
    private String os_version;

    public String getHostname() { return hostname; }
    public void setHostname(String hostname) { this.hostname = hostname; }

    public String getOs_version() { return os_version; }
    public void setOs_version(String os_version) { this.os_version = os_version; }
}