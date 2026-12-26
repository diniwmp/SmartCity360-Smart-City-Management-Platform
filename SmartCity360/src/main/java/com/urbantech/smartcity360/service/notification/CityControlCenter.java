// ---- CityControlCenter.java
package com.urbantech.smartcity360.service.notification;
//Mediator : Concrete Mediator

import com.urbantech.smartcity360.dao.NotificationDAO;
import com.urbantech.smartcity360.dao.UserDAO;
import com.urbantech.smartcity360.model.User;
import com.urbantech.smartcity360.model.enums.NotificationChannel;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.util.AppConstants;

import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;


public class CityControlCenter implements NotificationMediator {

    private static final Logger LOG = Logger.getLogger(CityControlCenter.class.getName());

    private final Map<NotificationChannel, ChannelColleague> channels = new EnumMap<>(NotificationChannel.class);
    private final UserDAO userDAO;
    private final NotificationDAO notificationDAO;

    public CityControlCenter(UserDAO userDAO, NotificationDAO notificationDAO) {
        this.userDAO = userDAO;
        this.notificationDAO = notificationDAO;
    }

    @Override
    public void registerChannel(ChannelColleague channel) {
        channels.put(channel.channel(), channel);
    }

    @Override
    public int publish(Alert alert, AlertColleague source) {
        if (alreadyReported(alert)) {
            return 0;
        }

        List<User> recipients = userDAO.findActiveByRoles(alert.getAlertType().getRecipientRoles());
        int created = 0;
        for (NotificationChannel type : channelsFor(alert.getSeverity())) {
            ChannelColleague channel = channels.get(type);
            if (channel == null) {
                continue;
            }
            for (User recipient : recipients) {
                channel.deliver(alert, recipient);
                created++;
            }
        }
        LOG.log(Level.FINE, "{0}: \"{1}\" ({2}) created {3} messages",
                new Object[]{source.sourceName(), alert.getTitle(), alert.getSeverity(), created});
        return created;
    }

    private Set<NotificationChannel> channelsFor(SeverityLevel severity) {
        return switch (severity) {
            case LOW, MEDIUM -> EnumSet.of(NotificationChannel.DASHBOARD);
            case HIGH -> EnumSet.of(NotificationChannel.DASHBOARD, NotificationChannel.EMAIL);
            case CRITICAL -> EnumSet.of(NotificationChannel.DASHBOARD, NotificationChannel.EMAIL, NotificationChannel.SMS);
        };
    }

    private boolean alreadyReported(Alert alert) {
        return alert.hasSourceRef() && notificationDAO.existsRecent(alert.getAlertType(), alert.getSourceRef(),
                LocalDateTime.now().minusHours(AppConstants.ALERT_DEDUPE_HOURS));
    }
}