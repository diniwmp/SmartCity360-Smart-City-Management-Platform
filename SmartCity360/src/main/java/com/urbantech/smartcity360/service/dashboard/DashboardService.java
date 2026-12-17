package com.urbantech.smartcity360.service.dashboard;

import com.urbantech.smartcity360.dto.LoggedInUser;
import com.urbantech.smartcity360.model.enums.EscalationStatus;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.model.enums.UserRole;
import com.urbantech.smartcity360.service.complaint.ComplaintManagementService;
import com.urbantech.smartcity360.service.complaint.ComplaintRow;
import com.urbantech.smartcity360.service.complaint.ComplaintStats;
import com.urbantech.smartcity360.service.dashboard.DashboardSummary.ChartPoint;
import com.urbantech.smartcity360.service.energy.EnergyMonitoringService;
import com.urbantech.smartcity360.service.energy.MeterRow;
import com.urbantech.smartcity360.service.lighting.LightingGridService;
import com.urbantech.smartcity360.service.lighting.StreetlightOverview;
import com.urbantech.smartcity360.service.notification.NotificationService;
import com.urbantech.smartcity360.service.sensor.SensorNetworkService;
import com.urbantech.smartcity360.service.waste.WasteManagementService;
import com.urbantech.smartcity360.service.waste.WasteOverview;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardService {

    private static final int TOP_METERS = 6;

    private static final String GREEN = "#22C55E";
    private static final String BLUE = "#2563EB";
    private static final String AMBER = "#F59E0B";
    private static final String RED = "#EF4444";
    private static final String GREY = "#94A3B8";
    private static final String PURPLE = "#7C3AED";
    private static final String TEAL = "#14B8A6";

    private final ComplaintManagementService complaintService;
    private final NotificationService notificationService;
    private final EnergyMonitoringService energyService;
    private final LightingGridService lightingService;
    private final WasteManagementService wasteService;
    private final SensorNetworkService sensorService;

    public DashboardService() {
        this(new ComplaintManagementService(), new NotificationService(), new EnergyMonitoringService(),
                new LightingGridService(), new WasteManagementService(), new SensorNetworkService());
    }

    public DashboardService(ComplaintManagementService complaintService, NotificationService notificationService,
                            EnergyMonitoringService energyService, LightingGridService lightingService,
                            WasteManagementService wasteService, SensorNetworkService sensorService) {
        this.complaintService = complaintService;
        this.notificationService = notificationService;
        this.energyService = energyService;
        this.lightingService = lightingService;
        this.wasteService = wasteService;
        this.sensorService = sensorService;
    }

    public DashboardSummary build(LoggedInUser user) {
        List<ComplaintRow> complaints = complaintService.getRows(user);

        DashboardSummary.DashboardSummaryBuilder summary = DashboardSummary.builder()
                .complaintStats(ComplaintStats.of(complaints))
                .notificationOverview(notificationService.getOverview(user))
                .complaintsBySeverity(complaintsBySeverity(complaints))
                .complaintsByStatus(complaintsByStatus(complaints));

        if (user.getRole() == UserRole.RESIDENT) {
            return summary.cityWide(false).build();
        }

        StreetlightOverview lights = lightingService.getOverview();
        WasteOverview waste = wasteService.getOverview();

        return summary.cityWide(true)
                .energyOverview(energyService.getOverview())
                .lightOverview(lights)
                .wasteOverview(waste)
                .sensorOverview(sensorService.getOverview())
                .lightsByStatus(lightsByStatus(lights))
                .binsByStatus(binsByStatus(waste))
                .energyByMeter(energyByMeter(energyService.getMeterRows()))
                .build();
    }


    private List<ChartPoint> complaintsBySeverity(List<ComplaintRow> rows) {
        Map<SeverityLevel, Long> counts = rows.stream()
                .collect(Collectors.groupingBy(ComplaintRow::getSeverity, Collectors.counting()));
        Map<SeverityLevel, String> colors = Map.of(SeverityLevel.LOW, GREEN, SeverityLevel.MEDIUM, BLUE,
                SeverityLevel.HIGH, AMBER, SeverityLevel.CRITICAL, RED);
        return Arrays.stream(SeverityLevel.values())
                .map(level -> new ChartPoint(level.getLabel(), counts.getOrDefault(level, 0L), colors.get(level)))
                .toList();
    }

    private List<ChartPoint> complaintsByStatus(List<ComplaintRow> rows) {
        Map<EscalationStatus, Long> counts = rows.stream()
                .collect(Collectors.groupingBy(ComplaintRow::getStatus, Collectors.counting()));
        Map<EscalationStatus, String> colors = Map.of(EscalationStatus.SUBMITTED, GREY,
                EscalationStatus.IN_PROGRESS, BLUE, EscalationStatus.ESCALATED, PURPLE,
                EscalationStatus.RESOLVED, GREEN, EscalationStatus.CLOSED, "#64748B");
        return Arrays.stream(EscalationStatus.values())
                .map(status -> new ChartPoint(status.getLabel(), counts.getOrDefault(status, 0L), colors.get(status)))
                .toList();
    }

    private List<ChartPoint> lightsByStatus(StreetlightOverview lights) {
        return List.of(new ChartPoint("On", lights.getOn(), GREEN),
                new ChartPoint("Dimmed", lights.getDim(), AMBER),
                new ChartPoint("Off", lights.getOff(), GREY),
                new ChartPoint("Faulty", lights.getFaulty(), RED));
    }

    private List<ChartPoint> binsByStatus(WasteOverview waste) {
        return List.of(new ChartPoint("Normal", waste.getNormal(), GREEN),
                new ChartPoint("Near full", waste.getNearFull(), AMBER),
                new ChartPoint("Overflowing", waste.getOverflowing(), RED));
    }

    private List<ChartPoint> energyByMeter(List<MeterRow> meters) {
        return meters.stream()
                .sorted(Comparator.comparingDouble(MeterRow::getTotalKwh).reversed())
                .limit(TOP_METERS)
                .map(meter -> new ChartPoint(meter.getMeterCode(), meter.getTotalKwh(), TEAL))
                .toList();
    }
}