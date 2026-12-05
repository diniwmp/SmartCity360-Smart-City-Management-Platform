package com.urbantech.smartcity360.model.enums;

public enum SensorProtocol {
    MQTT("MQTT", "Light messages, good for battery-powered sensors"),
    HTTP("HTTP", "Ordinary web requests, works with any network"),
    COAP("CoAP", "Very compact messages for tiny devices");

    private final String label;
    private final String description;

    SensorProtocol(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }
}