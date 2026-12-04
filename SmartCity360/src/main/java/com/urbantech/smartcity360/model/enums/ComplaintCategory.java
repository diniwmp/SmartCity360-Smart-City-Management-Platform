package com.urbantech.smartcity360.model.enums;

public enum ComplaintCategory {
    WASTE("Waste & Cleanliness", "bi-recycle"),
    ELECTRICITY("Electricity", "bi-lightning-charge"),
    NOISE("Noise", "bi-volume-up"),
    STREETLIGHT("Street Lights", "bi-lightbulb"),
    ROAD("Roads & Traffic", "bi-cone-striped"),
    OTHER("Other", "bi-three-dots");

    private final String label;
    private final String icon;

    ComplaintCategory(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
}