package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.dto.LoggedInUser;
import com.urbantech.smartcity360.model.ComplaintEntity;
import com.urbantech.smartcity360.model.enums.ComplaintCategory;
import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.EscalationStatus;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.util.DateFormats;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Optional;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ComplaintRow {
    private final Long id;
    private final String referenceNo;
    private final String title;
    private final ComplaintCategory category;
    private final SeverityLevel severity;
    private final EscalationStatus status;
    private final EscalationLevel level;
    private final String citizenName;
    private final String zoneName;
    private final String assigneeName;
    private final String createdLabel;
    private final boolean open;
    private final boolean canStart;
    private final boolean canResolve;
    private final boolean canEscalate;
    private final boolean canClose;
    private final String nextLevelLabel;

    public static ComplaintRow of(ComplaintEntity c, ComplaintAccessPolicy policy, LoggedInUser user) {
        EscalationStatus status = c.getStatus();
        boolean open = status.isOpen();
        boolean mayAct = policy.canAct(user, c);
        Optional<EscalationLevel> next = c.getCurrentLevel().next();

        return new ComplaintRow(c.getId(), c.getReferenceNo(), c.getTitle(), c.getCategory(), c.getSeverity(),
                status, c.getCurrentLevel(), c.getCitizen().getFullName(),
                c.getZone() == null ? "-" : c.getZone().getName(),
                c.getAssignedTo() == null ? "Unassigned" : c.getAssignedTo().getFullName(),
                DateFormats.dateTime(c.getCreatedAt()), open,
                mayAct && (status == EscalationStatus.SUBMITTED || status == EscalationStatus.ESCALATED),
                mayAct && open,
                mayAct && open && next.isPresent(),
                policy.canClose(user, c),
                next.map(EscalationLevel::getLabel).orElse(""));
    }
}