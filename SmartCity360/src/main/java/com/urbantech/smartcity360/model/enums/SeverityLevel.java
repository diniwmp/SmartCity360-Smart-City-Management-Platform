package com.urbantech.smartcity360.model.enums;

public enum SeverityLevel {
    LOW("Low", "Minor inconvenience, can wait"),
    MEDIUM("Medium", "Affects daily life"),
    HIGH("High", "Serious problem, needs quick action"),
    CRITICAL("Critical", "Danger or emergency");

    private final String label;
    private final String description;

    SeverityLevel(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }

    public boolean isAtMost(SeverityLevel limit) {
        return compareTo(limit) <= 0;
    }
}