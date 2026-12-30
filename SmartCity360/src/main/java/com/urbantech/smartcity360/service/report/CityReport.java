// Builder:Product
package com.urbantech.smartcity360.service.report;

import com.urbantech.smartcity360.util.DateFormats;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Getter
public final class CityReport {

    private final String title;
    private final String generatedBy;
    private final LocalDateTime generatedAt;
    private final List<ReportSection> sections;

    private CityReport(Builder builder) {
        this.title = builder.title;
        this.generatedBy = builder.generatedBy;
        this.generatedAt = builder.generatedAt;
        this.sections = List.copyOf(builder.sections);
    }

    public String getGeneratedAtLabel() {
        return DateFormats.dateTime(generatedAt);
    }


    public static class Builder {

        private final String title;
        private String generatedBy = "System";
        private LocalDateTime generatedAt = LocalDateTime.now();
        private final List<ReportSection> sections = new ArrayList<>();

        public Builder(String title) {
            this.title = title;
        }

        public Builder generatedBy(String generatedBy) {
            this.generatedBy = generatedBy;
            return this;
        }

        public Builder generatedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
            return this;
        }

        public Builder addSection(ReportSection section) {
            this.sections.add(section);
            return this;
        }

        public CityReport build() {
            if (title == null || title.isBlank()) {
                throw new IllegalStateException("A report needs a title.");
            }
            if (sections.isEmpty()) {
                throw new IllegalStateException("A report needs at least one section.");
            }
            return new CityReport(this);
        }
    }
}