package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.model.enums.AlertType;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.service.sensor.SensorNetworkService;
import com.urbantech.smartcity360.service.sensor.SensorReadingRow;

public class SensorAlertColleague extends AlertColleague implements AlertScanner {

    private final SensorNetworkService sensorService;

    public SensorAlertColleague(NotificationMediator mediator) {
        this(mediator, new SensorNetworkService());
    }

    public SensorAlertColleague(NotificationMediator mediator, SensorNetworkService sensorService) {
        super(mediator);
        this.sensorService = sensorService;
    }

    @Override
    public String sourceName() {
        return "Sensors";
    }

    @Override
    public int scan() {
        int raised = 0;
        for (SensorReadingRow row : sensorService.getReadingRows(null, true)) {
            String policies = String.join(", ", row.getViolatedPolicies());
            Alert alert = new Alert(AlertType.SENSOR, SeverityLevel.MEDIUM,
                    "Policy breached: " + policies,
                    String.format("Sensor %s (%s) recorded %s at %s.", row.getSensorCode(), row.getZoneName(),
                            row.getValueLabel(), row.getTimeLabel()),
                    "SENSOR-" + row.getSensorCode() + "@" + row.getTimeLabel());
            if (raise(alert)) {
                raised++;
            }
        }
        return raised;
    }
}