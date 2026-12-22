//Decorator: ConcreteComponent

package com.urbantech.smartcity360.service.energy;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;


public class RawEnergyDataStream implements MeterDataStream {

    private final String meterCode;
    private final double kwh;
    private final double voltage;
    private final LocalDateTime readingTime;

    public RawEnergyDataStream(String meterCode, double kwh, double voltage, LocalDateTime readingTime) {
        this.meterCode = meterCode;
        this.kwh = kwh;
        this.voltage = voltage;
        this.readingTime = readingTime;
    }

    @Override
    public byte[] getData() {
        String payload = String.format(Locale.ROOT, "meter=%s;kwh=%.2f;voltage=%.1f;time=%s",
                meterCode, kwh, voltage, readingTime.truncatedTo(ChronoUnit.SECONDS));
        return payload.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String getDescription() {
        return "Raw reading";
    }
}