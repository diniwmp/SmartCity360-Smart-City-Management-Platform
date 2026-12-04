package com.urbantech.smartcity360.model.enums;

public enum HistoryEvent {
    SUBMITTED("Complaint submitted", "bi-send"),
    PASSED_ON("Passed to the next level", "bi-arrow-up-right-circle"),
    ACCEPTED("Accepted by handler", "bi-person-check"),
    ESCALATED_MANUALLY("Escalated manually", "bi-megaphone"),
    WORK_STARTED("Work started", "bi-play-circle"),
    RESOLVED("Marked as resolved", "bi-check-circle"),
    CLOSED("Closed by resident", "bi-lock");

    private final String label;
    private final String icon;

    HistoryEvent(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
}