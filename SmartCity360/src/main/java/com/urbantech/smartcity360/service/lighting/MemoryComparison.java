package com.urbantech.smartcity360.service.lighting;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;

@Getter
@AllArgsConstructor
public class MemoryComparison implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final double BYTES_PER_MB = 1024.0 * 1024.0;
    private static final double MIN_BAR_PERCENT = 2.0;

    private final int lightCount;
    private final int distinctSpecs;
    private final long naiveObjects;
    private final long sharedObjects;
    private final long naiveEstimatedBytes;
    private final long sharedEstimatedBytes;
    private final long naiveMeasuredBytes;
    private final long sharedMeasuredBytes;
    private final long naiveMillis;
    private final long sharedMillis;

    public double getNaiveEstimatedMb() { return naiveEstimatedBytes / BYTES_PER_MB; }
    public double getSharedEstimatedMb() { return sharedEstimatedBytes / BYTES_PER_MB; }
    public double getNaiveMeasuredMb() { return naiveMeasuredBytes / BYTES_PER_MB; }
    public double getSharedMeasuredMb() { return sharedMeasuredBytes / BYTES_PER_MB; }

    public double getSavedPercent() {
        return naiveEstimatedBytes == 0 ? 0 : 100.0 * (1 - (double) sharedEstimatedBytes / naiveEstimatedBytes);
    }

    public double getSharedBarPercent() {
        return naiveEstimatedBytes == 0 ? 100
                : Math.max(MIN_BAR_PERCENT, 100.0 * sharedEstimatedBytes / naiveEstimatedBytes);
    }

    public double getObjectReductionFactor() {
        return sharedObjects == 0 ? 0 : (double) naiveObjects / sharedObjects;
    }
}