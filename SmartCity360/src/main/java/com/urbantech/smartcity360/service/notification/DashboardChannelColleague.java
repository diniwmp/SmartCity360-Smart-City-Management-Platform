// Mediator : Concrete Colleague
package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.dao.NotificationDAO;
import com.urbantech.smartcity360.model.User;
import com.urbantech.smartcity360.model.enums.NotificationChannel;

public class DashboardChannelColleague extends ChannelColleague {

    public DashboardChannelColleague(NotificationDAO notificationDAO) {
        super(notificationDAO);
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.DASHBOARD;
    }

    @Override
    protected boolean canReach(User recipient) {
        return true;
    }
}