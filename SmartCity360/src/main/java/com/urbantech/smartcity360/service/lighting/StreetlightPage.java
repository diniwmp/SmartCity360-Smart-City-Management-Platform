package com.urbantech.smartcity360.service.lighting;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class StreetlightPage {
    private final List<StreetlightRow> rows;
    private final int page;
    private final int pages;
    private final long total;
    private final String statusFilter;
    private final String streetFilter;
    private final String streetName;

    public boolean isHasPrevious() { return page > 1; }
    public boolean isHasNext() { return page < pages; }
}