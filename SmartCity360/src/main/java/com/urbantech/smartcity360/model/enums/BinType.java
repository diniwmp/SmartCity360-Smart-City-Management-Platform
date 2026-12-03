package com.urbantech.smartcity360.model.enums;

public enum BinType {
    GENERAL("General waste", "bi-trash"),
    RECYCLE("Recycling", "bi-recycle"),
    ORGANIC("Organic", "bi-flower1");

    private final String label;
    private final String icon;

    BinType(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
}