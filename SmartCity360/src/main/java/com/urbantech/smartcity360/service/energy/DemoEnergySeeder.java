package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.dao.EnergyMeterDAO;
import com.urbantech.smartcity360.dao.ZoneDAO;
import com.urbantech.smartcity360.model.EnergyMeterEntity;
import com.urbantech.smartcity360.model.ZoneEntity;
import com.urbantech.smartcity360.model.enums.OperationalStatus;
import com.urbantech.smartcity360.model.enums.SecurityLayer;
import com.urbantech.smartcity360.model.enums.ZoneType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

public class DemoEnergySeeder {

    private static final Logger LOG = Logger.getLogger(DemoEnergySeeder.class.getName());

    private static final List<Set<SecurityLayer>> LAYER_PROFILES = List.of(
            EnumSet.allOf(SecurityLayer.class),
            EnumSet.of(SecurityLayer.COMPRESSION, SecurityLayer.ENCRYPTION),
            EnumSet.of(SecurityLayer.AUTHENTICATION),
            EnumSet.allOf(SecurityLayer.class),
            EnumSet.noneOf(SecurityLayer.class),
            EnumSet.of(SecurityLayer.ENCRYPTION, SecurityLayer.AUTHENTICATION));

    private final EnergyMeterDAO meterDAO;
    private final ZoneDAO zoneDAO;
    private final EnergyMonitoringService monitoringService;

    public DemoEnergySeeder() {
        this(new EnergyMeterDAO(), new ZoneDAO(), new EnergyMonitoringService());
    }

    public DemoEnergySeeder(EnergyMeterDAO meterDAO, ZoneDAO zoneDAO, EnergyMonitoringService monitoringService) {
        this.meterDAO = meterDAO;
        this.zoneDAO = zoneDAO;
        this.monitoringService = monitoringService;
    }

    public void seedIfEmpty() {
        if (meterDAO.count() > 0) {
            LOG.info("Meters already exist, skipping seeding.");
            return;
        }
        List<ZoneEntity> buildings = zoneDAO.findByType(ZoneType.BUILDING);
        if (buildings.isEmpty()) {
            LOG.info("No buildings found, skipping meter seeding.");
            return;
        }

        for (ZoneEntity building : buildings) {
            EnergyMeterEntity meter = new EnergyMeterEntity();
            meter.setMeterCode("EM-" + building.getCode());
            meter.setZone(building);
            meter.setStatus(OperationalStatus.ACTIVE);
            meter.setInstalledDate(LocalDate.now().minusMonths(6));
            meterDAO.save(meter);
        }

        int rounds = LAYER_PROFILES.size();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < rounds; i++) {
            monitoringService.simulateReadings(LAYER_PROFILES.get(i), now.minusHours(rounds - i));
        }
        LOG.info("Demo meters seeded (" + buildings.size() + ") with " + rounds + " reading rounds each.");
    }
}