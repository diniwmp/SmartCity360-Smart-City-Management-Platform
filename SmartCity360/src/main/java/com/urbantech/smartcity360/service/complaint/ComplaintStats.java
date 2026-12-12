package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.model.enums.EscalationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class ComplaintStats {
    private final long total;
    private final long open;
    private final long escalated;
    private final long resolved;

    public static ComplaintStats of(List<ComplaintRow> rows) {
        return new ComplaintStats(rows.size(),
                rows.stream().filter(ComplaintRow::isOpen).count(),
                rows.stream().filter(r -> r.getStatus() == EscalationStatus.ESCALATED).count(),
                rows.stream().filter(r -> !r.isOpen()).count());
    }
}