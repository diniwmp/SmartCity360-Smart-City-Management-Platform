package com.urbantech.smartcity360.service.notification;
// Mediator : Concrete Colleague
import com.urbantech.smartcity360.dao.NotificationDAO;
import com.urbantech.smartcity360.model.User;
import com.urbantech.smartcity360.model.enums.NotificationChannel;
import com.urbantech.smartcity360.util.AppConstants;
import com.urbantech.smartcity360.util.TextUtil;

public class SmsChannelColleague extends ChannelColleague {

    public SmsChannelColleague(NotificationDAO notificationDAO) {
        super(notificationDAO);
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.SMS;
    }

    @Override
    protected boolean canReach(User recipient) {
        return recipient.getPhone() != null && !recipient.getPhone().isBlank();
    }

    @Override
    protected String formatMessage(Alert alert) {
        return TextUtil.abbreviate(alert.getTitle() + ": " + alert.getMessage(), AppConstants.SMS_MAX_LENGTH);
    }
}