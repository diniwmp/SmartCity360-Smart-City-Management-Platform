package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.model.NotificationEntity;
import com.urbantech.smartcity360.model.enums.DeliveryStatus;
import com.urbantech.smartcity360.model.enums.NotificationChannel;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.util.DateFormats;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class DeliveryRow {
    private final String timeLabel;
    private final String recipientName;
    private final NotificationChannel channel;
    private final SeverityLevel severity;
    private final String title;
    private final DeliveryStatus status;
    private final String failureReason;

    public static DeliveryRow of(NotificationEntity n) {
        return new DeliveryRow(DateFormats.dateTime(n.getCreatedAt()), n.getRecipient().getFullName(),
                n.getChannel(), n.getSeverity(), n.getTitle(), n.getDeliveryStatus(), reasonFor(n));
    }

    private static String reasonFor(NotificationEntity n) {
        if (n.getDeliveryStatus() != DeliveryStatus.FAILED) {
            return "";
        }
        return n.getChannel() == NotificationChannel.SMS ? "No phone number on file" : "No email address on file";
    }
}