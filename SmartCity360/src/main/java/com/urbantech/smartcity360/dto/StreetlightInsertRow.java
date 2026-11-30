package com.urbantech.smartcity360.dto;

import com.urbantech.smartcity360.model.enums.DeviceStatus;

public record StreetlightInsertRow(long specId, long zoneId, double latitude, double longitude,
                                   DeviceStatus status, int brightnessPercent) {
}