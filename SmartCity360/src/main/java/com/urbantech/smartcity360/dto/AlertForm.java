package com.urbantech.smartcity360.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AlertForm {
    private String alertType;
    private String severity;
    private String title;
    private String message;
}