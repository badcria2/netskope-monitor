package com.sura.monitoring.dto;

public enum AlertLevel {
    OK("success"),
    WARNING("warning"),
    CRITICAL("danger"),
    UNKNOWN("secondary");

    private final String cssClass;

    AlertLevel(String cssClass) {
        this.cssClass = cssClass;
    }

    public String getCssClass() {
        return cssClass;
    }
}
