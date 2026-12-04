package com.urbantech.smartcity360.model.enums;

public enum PolicyCategory {
    NOISE("Noise", "bi-volume-up"),
    PARKING("Parking", "bi-p-square"),
    ENERGY("Energy", "bi-lightning-charge"),
    OTHER("Other", "bi-journal-text");

    private final String label;
    private final String icon;

    PolicyCategory(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
}