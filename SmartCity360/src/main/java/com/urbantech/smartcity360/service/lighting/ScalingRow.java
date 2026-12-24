package com.urbantech.smartcity360.service.lighting;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ScalingRow {

    private static final double BYTES_PER_MB = 1024.0 * 1024.0;

    private final long lightCount;
    private final long naiveBytes;
    private final long sharedBytes;

    public double getNaiveMb() { return naiveBytes / BYTES_PER_MB; }
    public double getSharedMb() { return sharedBytes / BYTES_PER_MB; }
    public double getSavedPercent() { return naiveBytes == 0 ? 0 : 100.0 * (1 - (double) sharedBytes / naiveBytes); }
}