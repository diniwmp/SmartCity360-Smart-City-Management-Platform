// Mediator : Colleague (receiver)
package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.dao.NotificationDAO;
import com.urbantech.smartcity360.model.NotificationEntity;
import com.urbantech.smartcity360.model.User;
import com.urbantech.smartcity360.model.enums.DeliveryStatus;
import com.urbantech.smartcity360.model.enums.NotificationChannel;
import com.urbantech.smartcity360.util.TextUtil;

import java.time.LocalDateTime;


public abstract class ChannelColleague {

    private static final int TITLE_MAX = 150;
    private static final int REF_MAX = 60;

    private final NotificationDAO notificationDAO;

    protected ChannelColleague(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    public abstract NotificationChannel channel();

    protected abstract boolean canReach(User recipient);

    protected String formatMessage(Alert alert) {
        return alert.getMessage();
    }

    public final DeliveryStatus deliver(Alert alert, User recipient) {
        DeliveryStatus status = canReach(recipient) ? DeliveryStatus.SENT : DeliveryStatus.FAILED;

        NotificationEntity row = new NotificationEntity();
        row.setRecipient(recipient);
        row.setTitle(TextUtil.abbreviate(alert.getTitle(), TITLE_MAX));
        row.setMessage(formatMessage(alert));
        row.setAlertType(alert.getAlertType());
        row.setSeverity(alert.getSeverity());
        row.setChannel(channel());
        row.setDeliveryStatus(status);
        row.setRead(false);
        row.setSourceRef(alert.hasSourceRef() ? TextUtil.abbreviate(alert.getSourceRef(), REF_MAX) : null);
        row.setCreatedAt(LocalDateTime.now());
        notificationDAO.save(row);
        return status;
    }
}