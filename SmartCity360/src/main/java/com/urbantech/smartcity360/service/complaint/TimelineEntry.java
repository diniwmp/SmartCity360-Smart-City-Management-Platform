package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.model.ComplaintHistoryEntity;
import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.HistoryEvent;
import com.urbantech.smartcity360.util.DateFormats;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TimelineEntry {
    private static final String SYSTEM_ACTOR = "Escalation chain (automatic)";

    private final HistoryEvent event;
    private final String levelLabel;
    private final String note;
    private final String actorName;
    private final String timeLabel;

    public static TimelineEntry of(ComplaintHistoryEntity entry) {
        HistoryEvent event = entry.getEventType() == null ? HistoryEvent.ACCEPTED : entry.getEventType();
        return new TimelineEntry(event, levelLabel(entry.getFromLevel(), entry.getToLevel()),
                entry.getActionNote() == null ? "" : entry.getActionNote(),
                entry.getHandledBy() == null ? SYSTEM_ACTOR : entry.getHandledBy().getFullName(),
                DateFormats.dateTime(entry.getActionTime()));
    }

    private static String levelLabel(EscalationLevel from, EscalationLevel to) {
        if (from == null || from == to) {
            return to.getLabel();
        }
        return from.getLabel() + " \u2192 " + to.getLabel();
    }
}