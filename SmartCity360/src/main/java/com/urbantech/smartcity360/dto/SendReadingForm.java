package com.urbantech.smartcity360.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SendReadingForm {
    private String meterId;
    private String kwh;
    private String voltage;
    private String[] layers;
}