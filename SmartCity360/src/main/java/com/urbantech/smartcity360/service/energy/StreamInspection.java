package com.urbantech.smartcity360.service.energy;

import com.urbantech.smartcity360.model.enums.SecurityLayer;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class StreamInspection {
    private final Long readingId;
    private final String meterCode;
    private final List<SecurityLayer> layers;
    private final List<StageInfo> stages;
    private final List<Step> steps;
    private final boolean verified;
    private final String originalPayload;
    private final String message;

    @Getter
    @AllArgsConstructor
    public static class StageInfo {
        private final String label;
        private final int sizeBytes;
        private final String preview;
    }

    @Getter
    @AllArgsConstructor
    public static class Step {
        private final String label;
        private final boolean passed;
    }
}