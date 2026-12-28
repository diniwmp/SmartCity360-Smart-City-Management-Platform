package com.urbantech.smartcity360.service.notification;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public class ScanSummary {
    private final Map<String, Integer> alertsBySource;

    public int getTotal() {
        return alertsBySource.values().stream().mapToInt(Integer::intValue).sum();
    }

    public String toMessage() {
        if (getTotal() == 0) {
            return "Checked the city: nothing new to report.";
        }
        String details = alertsBySource.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(entry -> entry.getKey() + " " + entry.getValue())
                .collect(Collectors.joining(", "));
        return "Checked the city: " + getTotal() + " new alerts (" + details + ").";
    }
}