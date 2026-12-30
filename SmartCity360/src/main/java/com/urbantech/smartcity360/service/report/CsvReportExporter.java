package com.urbantech.smartcity360.service.report;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class CsvReportExporter implements ReportExporter {

    private static final String BOM = "\uFEFF";
    private static final String NEW_LINE = "\r\n";
    private static final String FORMULA_STARTS = "=+@\t\r";

    @Override
    public byte[] export(CityReport report) {
        StringBuilder csv = new StringBuilder(BOM);
        appendLine(csv, List.of(report.getTitle()));
        appendLine(csv, List.of("Generated", report.getGeneratedAtLabel(), "By", report.getGeneratedBy()));
        appendLine(csv, List.of());

        for (ReportSection section : report.getSections()) {
            appendLine(csv, List.of(section.getTitle()));
            appendLine(csv, section.getHeaders());
            section.getRows().forEach(row -> appendLine(csv, row));
            if (!section.getNote().isEmpty()) {
                appendLine(csv, List.of("Note", section.getNote()));
            }
            appendLine(csv, List.of());
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private void appendLine(StringBuilder csv, List<String> fields) {
        csv.append(String.join(",", fields.stream().map(this::escape).toList())).append(NEW_LINE);
    }

    private String escape(String field) {
        String value = neutralizeFormula(field == null ? "" : field);
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        return needsQuotes ? "\"" + value.replace("\"", "\"\"") + "\"" : value;
    }

    private String neutralizeFormula(String value) {
        if (value.isEmpty()) {
            return value;
        }
        char first = value.charAt(0);
        boolean formula = FORMULA_STARTS.indexOf(first) >= 0
                || (first == '-' && value.length() > 1 && !Character.isDigit(value.charAt(1)));
        return formula ? "'" + value : value;
    }
}