package com.urbantech.smartcity360.service.lighting;
//Flyweight pattern: Shared state (intrinsic)
import lombok.Getter;


@Getter
public final class SharedStreetlight {

    private final long specId;
    private final String specCode;
    private final String modelName;
    private final int wattage;
    private final String bulbType;
    private final int colorTemperatureK;
    private final int lifespanHours;

    SharedStreetlight(long specId, String specCode, String modelName, int wattage,
                      String bulbType, int colorTemperatureK, int lifespanHours) {
        this.specId = specId;
        this.specCode = specCode;
        this.modelName = modelName;
        this.wattage = wattage;
        this.bulbType = bulbType;
        this.colorTemperatureK = colorTemperatureK;
        this.lifespanHours = lifespanHours;
    }
}