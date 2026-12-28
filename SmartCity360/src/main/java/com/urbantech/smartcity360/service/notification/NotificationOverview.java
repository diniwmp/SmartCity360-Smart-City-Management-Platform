package com.urbantech.smartcity360.service.notification;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class NotificationOverview {
    private final long unread;
    private final long criticalUnread;
    private final long total;
    private final long messagesSent;
}