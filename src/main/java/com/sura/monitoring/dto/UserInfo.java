package com.sura.monitoring.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public  class UserInfo {
    private String username;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}