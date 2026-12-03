package com.urbantech.smartcity360.model.enums;

import java.util.*;

import static com.urbantech.smartcity360.model.enums.UserRole.*;


public enum AppModule {

    DASHBOARD("Dashboard", "/dashboard", "bi-speedometer2", true, UserRole.values()),
    ZONES("Smart Zones", "/zones", "bi-diagram-3", true, ADMIN, CITY_MANAGER, SUPERVISOR),
    ENERGY("Energy Monitoring", "/energy", "bi-lightning-charge", true, ADMIN, CITY_MANAGER, SUPERVISOR, FIELD_STAFF),
    COMPLAINTS("Complaints", "/complaints", "bi-chat-left-text", true, UserRole.values()),
    STREETLIGHTS("Street Lights", "/streetlights", "bi-lightbulb", true, ADMIN, CITY_MANAGER, SUPERVISOR, FIELD_STAFF),
    POLICIES("City Policies", "/policies", "bi-journal-code", true, ADMIN, CITY_MANAGER),
    SENSORS("Sensor Network", "/sensors", "bi-broadcast", true, ADMIN, CITY_MANAGER, SUPERVISOR, FIELD_STAFF),
    WASTE("Waste Management", "/waste", "bi-recycle", true, ADMIN, CITY_MANAGER, SUPERVISOR, FIELD_STAFF),
    NOTIFICATIONS("Notifications", "/notifications", "bi-bell", true, UserRole.values()),
    REPORTS("Reports", "/reports", "bi-file-earmark-bar-graph", true, ADMIN, CITY_MANAGER, SUPERVISOR);

    private final String label;
    private final String path;
    private final String icon;
    private final boolean available;
    private final Set<UserRole> allowedRoles;

    AppModule(String label, String path, String icon, boolean available, UserRole... roles) {
        this.label = label;
        this.path = path;
        this.icon = icon;
        this.available = available;
        this.allowedRoles = EnumSet.copyOf(Arrays.asList(roles));
    }

    public String getLabel() { return label; }
    public String getPath() { return path; }
    public String getIcon() { return icon; }
    public boolean isAvailable() { return available; }

    public boolean isAllowedFor(UserRole role) {
        return allowedRoles.contains(role);
    }


    public boolean matches(String servletPath) {
        return servletPath.equals(path) || servletPath.startsWith(path + "/");
    }

    public static List<AppModule> visibleFor(UserRole role) {
        return Arrays.stream(values()).filter(m -> m.isAllowedFor(role)).toList();
    }

    public static Optional<AppModule> findByPath(String servletPath) {
        return Arrays.stream(values()).filter(m -> m.matches(servletPath)).findFirst();
    }
}