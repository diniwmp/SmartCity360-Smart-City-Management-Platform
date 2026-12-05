package com.urbantech.smartcity360.model.enums;

public enum PowerSummary {

    ON("On"),
    OFF("Off"),
    PARTIAL("Partly on");

    private final String label;

    PowerSummary(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}