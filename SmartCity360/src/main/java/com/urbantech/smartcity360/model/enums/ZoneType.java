package com.urbantech.smartcity360.model.enums;

import java.util.Optional;

public enum ZoneType {
    CITY("City", "bi-buildings"),
    DISTRICT("District", "bi-map"),
    STREET("Street", "bi-signpost-split"),
    BUILDING("Building", "bi-building");

    private final String label;
    private final String icon;

    ZoneType(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }

    public Optional<ZoneType> childType() {
        return switch (this) {
            case CITY -> Optional.of(DISTRICT);
            case DISTRICT -> Optional.of(STREET);
            case STREET -> Optional.of(BUILDING);
            case BUILDING -> Optional.empty();
        };
    }
}