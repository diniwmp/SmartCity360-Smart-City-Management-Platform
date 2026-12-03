package com.urbantech.smartcity360.model.enums;

public enum BinStatus {
    NORMAL("Normal"),
    NEAR_FULL("Near full"),
    OVERFLOW("Overflowing");

    public static final int NEAR_FULL_PERCENT = 75;
    public static final int OVERFLOW_PERCENT = 95;

    private final String label;

    BinStatus(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    public boolean needsCollection() {
        return this != NORMAL;
    }

    public static BinStatus fromFillLevel(int fillLevelPercent) {
        if (fillLevelPercent >= OVERFLOW_PERCENT) {
            return OVERFLOW;
        }
        return fillLevelPercent >= NEAR_FULL_PERCENT ? NEAR_FULL : NORMAL;
    }
}