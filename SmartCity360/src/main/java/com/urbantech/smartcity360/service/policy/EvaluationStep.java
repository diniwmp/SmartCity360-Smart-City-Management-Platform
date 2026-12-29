package com.urbantech.smartcity360.service.policy;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EvaluationStep {
    private final String description;
    private final boolean met;
    private final String detail;
}