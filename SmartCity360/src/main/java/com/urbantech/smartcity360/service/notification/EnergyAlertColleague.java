// Mediator : Concrete Colleague
package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.dao.EnergyMeterDAO;
import com.urbantech.smartcity360.dao.EnergyReadingDAO;
import com.urbantech.smartcity360.model.EnergyMeterEntity;
import com.urbantech.smartcity360.model.EnergyReadingEntity;
import com.urbantech.smartcity360.model.enums.AlertType;
import com.urbantech.smartcity360.model.enums.OperationalStatus;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.util.AppConstants;

public class EnergyAlertColleague extends AlertColleague implements AlertScanner {

    private static final double PERCENT = 100.0;

    private final EnergyMeterDAO meterDAO;
    private final EnergyReadingDAO readingDAO;

    public EnergyAlertColleague(NotificationMediator mediator) {
        this(mediator, new EnergyMeterDAO(), new EnergyReadingDAO());
    }

    public EnergyAlertColleague(NotificationMediator mediator, EnergyMeterDAO meterDAO, EnergyReadingDAO readingDAO) {
        super(mediator);
        this.meterDAO = meterDAO;
        this.readingDAO = readingDAO;
    }

    @Override
    public String sourceName() {
        return "Energy meters";
    }

    @Override
    public int scan() {
        return scanFaultyMeters() + scanHighUsage();
    }

    private int scanFaultyMeters() {
        int raised = 0;
        for (EnergyMeterEntity meter : meterDAO.findAllWithZone()) {
            if (meter.getStatus() == OperationalStatus.FAULTY) {
                Alert alert = new Alert(AlertType.ENERGY, SeverityLevel.HIGH,
                        "Energy meter faulty: " + meter.getMeterCode(),
                        String.format("Meter %s in %s is reporting a fault.", meter.getMeterCode(),
                                meter.getZone().getName()),
                        "EM-FAULT-" + meter.getMeterCode());
                if (raise(alert)) {
                    raised++;
                }
            }
        }
        return raised;
    }

    private int scanHighUsage() {
        int raised = 0;
        for (EnergyReadingEntity reading : readingDAO.findRecent(null, AppConstants.ENERGY_SCAN_READINGS)) {
            Double rated = reading.getMeter().getZone().getRatedLoadKw();
            if (rated != null && rated > 0 && reading.getKwhValue() >= rated * AppConstants.HIGH_ENERGY_USE_RATIO) {
                Alert alert = new Alert(AlertType.ENERGY, SeverityLevel.MEDIUM,
                        "High energy use: " + reading.getMeter().getZone().getName(),
                        String.format("%s used %.1f kWh, which is %.0f%% of its %.0f kW capacity.",
                                reading.getMeter().getMeterCode(), reading.getKwhValue(),
                                reading.getKwhValue() * PERCENT / rated, rated),
                        "EM-USE-" + reading.getId());
                if (raise(alert)) {
                    raised++;
                }
            }
        }
        return raised;
    }
}