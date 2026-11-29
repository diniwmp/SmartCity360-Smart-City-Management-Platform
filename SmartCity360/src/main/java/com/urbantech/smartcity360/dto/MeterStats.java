package com.urbantech.smartcity360.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class MeterStats {
    private final Long meterId;
    private final Long readingCount;
    private final Double totalKwh;
    private final LocalDateTime lastReading;
}