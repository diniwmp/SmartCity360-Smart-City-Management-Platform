package com.urbantech.smartcity360.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SensorForm {
    private String sensorCode;
    private String sensorType;
    private String protocol;
    private String zoneId;
}