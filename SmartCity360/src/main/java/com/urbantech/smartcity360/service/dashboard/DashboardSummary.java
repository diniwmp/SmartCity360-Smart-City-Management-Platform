package com.urbantech.smartcity360.service.dashboard;

import com.urbantech.smartcity360.service.complaint.ComplaintStats;
import com.urbantech.smartcity360.service.energy.EnergyOverview;
import com.urbantech.smartcity360.service.lighting.StreetlightOverview;
import com.urbantech.smartcity360.service.notification.NotificationOverview;
import com.urbantech.smartcity360.service.sensor.SensorOverview;
import com.urbantech.smartcity360.service.waste.WasteOverview;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;


@Getter
@Builder
public class DashboardSummary {

    @Getter
    @AllArgsConstructorzone
    @NoArgsConstructor
    @Builder
    public static class ChartPoint {
        private String label;
        private double value;
        private String color;
    }

    private final boolean cityWide;

    private final ComplaintStats complaintStats;
    private final NotificationOverview notificationOverview;

    private final EnergyOverview energyOverview;
    private final StreetlightOverview lightOverview;
    private final WasteOverview wasteOverview;
    private final SensorOverview sensorOverview;

    private final List<ChartPoint> complaintsBySeverity;
    private final List<ChartPoint> complaintsByStatus;
    private final List<ChartPoint> lightsByStatus;
    private final List<ChartPoint> binsByStatus;
    private final List<ChartPoint> energyByMeter;
}