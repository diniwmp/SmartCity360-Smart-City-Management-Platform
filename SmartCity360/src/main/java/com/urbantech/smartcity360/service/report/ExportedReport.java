package com.urbantech.smartcity360.service.report;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ExportedReport {
    private final byte[] content;
    private final String contentType;
    private final String fileName;
}