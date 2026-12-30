package com.urbantech.smartcity360.service.report;
//Visitor:ConcreteVisitor 2
import com.urbantech.smartcity360.service.zone.ZoneUsageReport;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class MaintenanceCostVisitor implements ZoneReportVisitor {

    private static final String PERCENT_SCALE = "100";
    private static final String NO_STREET = "-";

    private static final class DistrictTotals {
        private final String name;
        private final BigDecimal cost;
        private final int buildings;
        private int streets;

        private DistrictTotals(String name, BigDecimal cost, int buildings) {
            this.name = name;
            this.cost = cost;
            this.buildings = buildings;
        }
    }

    private final List<DistrictTotals> districts = new ArrayList<>();
    private final List<BuildingCost> buildingCosts = new ArrayList<>();
    private BigDecimal cityTotal = BigDecimal.ZERO;
    private DistrictTotals currentDistrict;
    private String currentStreet = NO_STREET;

    @Override
    public void visit(ZoneGroupElement group) {
        ZoneUsageReport report = group.getReport();
        switch (report.getZoneType()) {
            case CITY -> cityTotal = cityTotal.add(report.getMaintenanceCost());
            case DISTRICT -> {
                currentDistrict = new DistrictTotals(report.getName(), report.getMaintenanceCost(), report.getBuildingCount());
                districts.add(currentDistrict);
                currentStreet = NO_STREET;
            }
            case STREET -> {
                currentStreet = report.getName();
                if (currentDistrict != null) {
                    currentDistrict.streets++;
                }
            }
            case BUILDING -> {  }
        }
    }

    @Override
    public void visit(ZoneBuildingElement building) {
        ZoneUsageReport report = building.getReport();
        buildingCosts.add(new BuildingCost(report.getName(), currentStreet, report.getMaintenanceCost()));
    }

    public List<DistrictCost> getDistrictCosts() {
        return districts.stream()
                .map(d -> new DistrictCost(d.name, d.streets, d.buildings, d.cost, shareOfCity(d.cost)))
                .toList();
    }

    public List<BuildingCost> getTopBuildings(int limit) {
        return buildingCosts.stream()
                .sorted(Comparator.comparing(BuildingCost::cost).reversed())
                .limit(limit)
                .toList();
    }

    public BigDecimal getCityTotal() {
        return cityTotal;
    }

    private double shareOfCity(BigDecimal cost) {
        if (cityTotal.signum() == 0) {
            return 0;
        }
        return cost.multiply(new BigDecimal(PERCENT_SCALE)).divide(cityTotal, 1, RoundingMode.HALF_UP).doubleValue();
    }

    public record DistrictCost(String name, int streets, int buildings, BigDecimal cost, double sharePercent) { }

    public record BuildingCost(String name, String street, BigDecimal cost) { }
}