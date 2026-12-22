 package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.model.EnergyReadingEntity;
import com.urbantech.smartcity360.model.enums.SecurityLayer;
import com.urbantech.smartcity360.util.DateFormats;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ReadingRow {
    private final Long id;
    private final String meterCode;
    private final String zoneName;
    private final double kwhValue;
    private final double voltage;
    private final String timeLabel;
    private final List<SecurityLayer> layers;
    private final int payloadBytes;

    public static ReadingRow of(EnergyReadingEntity reading) {
        return new ReadingRow(reading.getId(), reading.getMeter().getMeterCode(),
                reading.getMeter().getZone().getName(), reading.getKwhValue(),
                reading.getVoltage() == null ? 0 : reading.getVoltage(),
                DateFormats.dateTime(reading.getReadingTime()),
                SecurityLayer.parseList(reading.getLayersApplied()),
                decodedLength(reading.getSecuredPayload()));
    }

    private static int decodedLength(String base64) {
        if (base64 == null || base64.isEmpty()) {
            return 0;
        }
        int padding = base64.endsWith("==") ? 2 : base64.endsWith("=") ? 1 : 0;
        return base64.length() * 3 / 4 - padding;
    }
}