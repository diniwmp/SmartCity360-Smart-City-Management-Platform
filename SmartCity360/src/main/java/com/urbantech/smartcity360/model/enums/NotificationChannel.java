package com.urbantech.smartcity360.model.enums;

public enum NotificationChannel {
    EMAIL("Email", "bi-envelope"),
    SMS("SMS", "bi-chat-dots"),
    DASHBOARD("Dashboard", "bi-bell");

    private final String label;
    private final String icon;

    NotificationChannel(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
}