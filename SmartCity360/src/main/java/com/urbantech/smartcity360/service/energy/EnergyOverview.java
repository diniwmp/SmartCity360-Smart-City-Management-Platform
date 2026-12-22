package com.urbantech.smartcity360.service.energy;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EnergyOverview {
    private final long totalMeters;
    private final long activeMeters;
    private final long totalReadings;
    private final double totalKwh;
    private final long securedReadings;
    private final int securedPercent;
}