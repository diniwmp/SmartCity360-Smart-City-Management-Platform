// chain of Responsibility : Request
package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.model.ComplaintEntity;
import com.urbantech.smartcity360.model.ComplaintHistoryEntity;
import com.urbantech.smartcity360.model.User;
import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.EscalationStatus;
import com.urbantech.smartcity360.model.enums.HistoryEvent;
import com.urbantech.smartcity360.model.enums.SeverityLevel;

import java.util.ArrayList;
import java.util.List;


public class EscalationRequest {

    private final ComplaintEntity complaint;
    private final User actor;
    private final List<ComplaintHistoryEntity> trail = new ArrayList<>();
    private boolean escalated;

    public EscalationRequest(ComplaintEntity complaint, User actor) {
        this.complaint = complaint;
        this.actor = actor;
    }

    public SeverityLevel getSeverity() {
        return complaint.getSeverity();
    }

    public List<ComplaintHistoryEntity> getTrail() {
        return List.copyOf(trail);
    }

    public void recordSubmission() {
        trail.add(HistoryEntries.create(HistoryEvent.SUBMITTED, null, complaint.getCurrentLevel(),
                "Complaint submitted with " + getSeverity().getLabel() + " severity.", actor));
    }

    public void recordPass(EscalationLevel from, EscalationLevel to, String note) {
        trail.add(HistoryEntries.create(HistoryEvent.PASSED_ON, from, to, note, null));
        complaint.setCurrentLevel(to);
        escalated = true;
    }

    public void recordAccepted(EscalationLevel level, String note) {
        complaint.setCurrentLevel(level);
        complaint.setStatus(escalated ? EscalationStatus.ESCALATED : EscalationStatus.SUBMITTED);
        trail.add(HistoryEntries.create(HistoryEvent.ACCEPTED, level, level, note, null));
    }

    public void recordManualEscalation(EscalationLevel from, EscalationLevel to, String reason) {
        trail.add(HistoryEntries.create(HistoryEvent.ESCALATED_MANUALLY, from, to, reason, actor));
        escalated = true;
    }
}