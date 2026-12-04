package com.urbantech.smartcity360.model.enums;

public enum DeviceStatus {
    ON("On", 100),
    DIM("Dimmed", 50),
    OFF("Off", 0),
    FAULTY("Faulty", 0);

    private final String label;
    private final int brightnessPercent;

    DeviceStatus(String label, int brightnessPercent) {
        this.label = label;
        this.brightnessPercent = brightnessPercent;
    }

    public String getLabel() { return label; }
    public int getBrightnessPercent() { return brightnessPercent; }

    public boolean isLit() {
        return this == ON || this == DIM;
    }
}