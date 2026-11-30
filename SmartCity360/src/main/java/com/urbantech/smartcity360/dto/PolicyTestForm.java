package com.urbantech.smartcity360.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class PolicyTestForm {
    private String ruleText;
    private Map<String, String> values = new LinkedHashMap<>();
    private String time;
}