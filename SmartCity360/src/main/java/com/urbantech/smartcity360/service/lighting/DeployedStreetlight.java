package com.urbantech.smartcity360.service.lighting;
//Flyweight pattern: Concrete Context -extrinsic(Unique)
import com.urbantech.smartcity360.model.StreetlightSpecEntity;
import com.urbantech.smartcity360.model.enums.DeviceStatus;
import lombok.Getter;

import java.util.Locale;


@Getter
public class DeployedStreetlight extends AbstractStreetlight {

    private final long id;
    private final long zoneId;
    private final double latitude;
    private final double longitude;
    private final DeviceStatus status;
    private final int brightnessPercent;

    private final SharedStreetlight sharedStreetlight;

    public DeployedStreetlight(long id, long zoneId, double latitude, double longitude,
                               DeviceStatus status, int brightnessPercent, StreetlightSpecEntity spec) {
        this.id = id;
        this.zoneId = zoneId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.brightnessPercent = brightnessPercent;
        this.sharedStreetlight = SharedStreetlightPool.getSharedStreetlight(spec);
    }

    @Override
    public String display() {
        return String.format(Locale.ROOT, "Light #%d | %s (%d W) | %s, %d%% | %.5f, %.5f",
                id, sharedStreetlight.getSpecCode(), sharedStreetlight.getWattage(),
                status.getLabel(), brightnessPercent, latitude, longitude);
    }

    @Override
    public double currentPowerWatts() {
        return sharedStreetlight.getWattage() * brightnessPercent / 100.0;
    }
}