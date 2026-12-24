package com.urbantech.smartcity360.service.lighting;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StreetlightOverview {
    private final long total;
    private final long on;
    private final long dim;
    private final long off;
    private final long faulty;
    private final long lit;
    private final double powerKw;
}