package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.dto.MeterStats;
import com.urbantech.smartcity360.model.EnergyMeterEntity;
import com.urbantech.smartcity360.model.enums.OperationalStatus;
import com.urbantech.smartcity360.util.DateFormats;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MeterRow {
    private final Long id;
    private final String meterCode;
    private final String zoneName;
    private final String zoneCode;
    private final OperationalStatus status;
    private final boolean active;
    private final long readingCount;
    private final double totalKwh;
    private final String lastReadingLabel;

    public static MeterRow of(EnergyMeterEntity meter, MeterStats stats) {
        long count = stats == null ? 0 : stats.getReadingCount();
        double kwh = stats == null || stats.getTotalKwh() == null ? 0 : Math.round(stats.getTotalKwh() * 100) / 100.0;
        return new MeterRow(meter.getId(), meter.getMeterCode(), meter.getZone().getName(), meter.getZone().getCode(),
                meter.getStatus(), meter.getStatus() == OperationalStatus.ACTIVE, count, kwh,
                stats == null ? "-" : DateFormats.dateTime(stats.getLastReading()));
    }
}