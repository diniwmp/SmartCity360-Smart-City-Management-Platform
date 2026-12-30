package com.urbantech.smartcity360.service.policy;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

public enum PolicyVariable {
    NOISE("Noise level", "dB", 78),
    AIR_QUALITY("Air quality index", "AQI", 60),
    TEMPERATURE("Temperature", "\u00B0C", 30),
    PARKED_MINUTES("Parked time", "minutes", 150);

    private final String label;
    private final String unit;
    private final double sampleValue;

    PolicyVariable(String label, String unit, double sampleValue) {
        this.label = label;
        this.unit = unit;
        this.sampleValue = sampleValue;
    }

    public String getLabel() { return label; }
    public String getUnit() { return unit; }
    public double getSampleValue() { return sampleValue; }

    public static Optional<PolicyVariable> fromName(String name) {
        return Arrays.stream(values()).filter(variable -> variable.name().equals(name)).findFirst();
    }

    public static String namesList() {
        return Arrays.stream(values()).map(Enum::name).collect(Collectors.joining(", "));
    }
}