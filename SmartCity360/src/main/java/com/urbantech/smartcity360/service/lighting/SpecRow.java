package com.urbantech.smartcity360.service.lighting;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SpecRow {

    private final String specCode;
    private final String modelName;
    private final int wattage;
    private final String bulbType;
    private final int colorTemperatureK;
    private final int lifespanHours;
    private final long usageCount;

    public static SpecRow of(SharedStreetlight shared, long usageCount) {
        return new SpecRow(shared.getSpecCode(), shared.getModelName(), shared.getWattage(), shared.getBulbType(),
                shared.getColorTemperatureK(), shared.getLifespanHours(), usageCount);
    }
}