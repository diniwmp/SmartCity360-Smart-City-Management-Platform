package com.urbantech.smartcity360.service.policy;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PolicyTestResult {
    private final String understoodAs;
    private final boolean triggered;
    private final List<EvaluationStep> steps;
}