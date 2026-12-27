package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.dao.NotificationDAO;
import com.urbantech.smartcity360.model.User;
import com.urbantech.smartcity360.model.enums.NotificationChannel;

public class EmailChannelColleague extends ChannelColleague {

    public EmailChannelColleague(NotificationDAO notificationDAO) {
        super(notificationDAO);
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    protected boolean canReach(User recipient) {
        return recipient.getEmail() != null && !recipient.getEmail().isBlank();
    }
}