package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.model.NotificationEntity;
import com.urbantech.smartcity360.model.enums.AlertType;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.util.DateFormats;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationRow {
    private final Long id;
    private final String title;
    private final String message;
    private final AlertType alertType;
    private final SeverityLevel severity;
    private final boolean read;
    private final String timeLabel;

    public static NotificationRow of(NotificationEntity n) {
        return new NotificationRow(n.getId(), n.getTitle(), n.getMessage(), n.getAlertType(), n.getSeverity(),
                n.isRead(), DateFormats.dateTime(n.getCreatedAt()));
    }
}