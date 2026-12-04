package com.urbantech.smartcity360.model.enums;

import java.util.Arrays;
import java.util.Optional;


public enum EscalationLevel {
    LOCAL_STAFF("Local Staff", SeverityLevel.LOW, UserRole.FIELD_STAFF, "bi-person-gear"),
    SUPERVISOR("Supervisor", SeverityLevel.HIGH, UserRole.SUPERVISOR, "bi-person-badge"),
    CITY_MANAGER("City Manager", SeverityLevel.CRITICAL, UserRole.CITY_MANAGER, "bi-bank");

    private final String label;
    private final SeverityLevel maxSeverity;
    private final UserRole responderRole;
    private final String icon;

    EscalationLevel(String label, SeverityLevel maxSeverity, UserRole responderRole, String icon) {
        this.label = label;
        this.maxSeverity = maxSeverity;
        this.responderRole = responderRole;
        this.icon = icon;
    }

    public String getLabel() { return label; }
    public SeverityLevel getMaxSeverity() { return maxSeverity; }
    public UserRole getResponderRole() { return responderRole; }
    public String getIcon() { return icon; }

    public boolean canHandle(SeverityLevel severity) {
        return severity.isAtMost(maxSeverity);
    }

    public boolean isAtMost(EscalationLevel other) {
        return compareTo(other) <= 0;
    }

    public Optional<EscalationLevel> next() {
        return switch (this) {
            case LOCAL_STAFF -> Optional.of(SUPERVISOR);
            case SUPERVISOR -> Optional.of(CITY_MANAGER);
            case CITY_MANAGER -> Optional.empty();
        };
    }

    public static Optional<EscalationLevel> forRole(UserRole role) {
        return Arrays.stream(values()).filter(level -> level.responderRole == role).findFirst();
    }
}