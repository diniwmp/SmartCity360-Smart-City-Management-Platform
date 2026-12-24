package com.urbantech.smartcity360.service.lighting;

import com.urbantech.smartcity360.model.enums.DeviceStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class StreetlightRow {

    private final long id;
    private final String zoneName;
    private final double latitude;
    private final double longitude;
    private final DeviceStatus status;
    private final int brightnessPercent;
    private final String specCode;
    private final int wattage;
    private final double powerWatts;
    private final String summary;

    public static StreetlightRow of(DeployedStreetlight light, String zoneName) {
        SharedStreetlight shared = light.getSharedStreetlight();
        return new StreetlightRow(light.getId(), zoneName, light.getLatitude(), light.getLongitude(),
                light.getStatus(), light.getBrightnessPercent(), shared.getSpecCode(), shared.getWattage(),
                light.currentPowerWatts(), light.display());
    }
}