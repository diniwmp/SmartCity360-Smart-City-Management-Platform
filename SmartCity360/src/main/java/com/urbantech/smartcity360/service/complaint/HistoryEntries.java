package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.model.ComplaintHistoryEntity;
import com.urbantech.smartcity360.model.User;
import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.HistoryEvent;
import com.urbantech.smartcity360.util.AppConstants;
import com.urbantech.smartcity360.util.TextUtil;

import java.time.LocalDateTime;

final class HistoryEntries {

    private HistoryEntries() { }

    static ComplaintHistoryEntity create(HistoryEvent event, EscalationLevel from, EscalationLevel to,
                                         String note, User actor) {
        ComplaintHistoryEntity entry = new ComplaintHistoryEntity();
        entry.setEventType(event);
        entry.setFromLevel(from);
        entry.setToLevel(to);
        entry.setActionNote(TextUtil.abbreviate(note, AppConstants.COMPLAINT_NOTE_MAX));
        entry.setHandledBy(actor);
        entry.setActionTime(LocalDateTime.now());
        return entry;
    }
}