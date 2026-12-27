package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.dao.NotificationDAO;

import java.util.logging.Logger;

public class DemoNotificationSeeder {

    private static final Logger LOG = Logger.getLogger(DemoNotificationSeeder.class.getName());

    private final NotificationDAO notificationDAO;
    private final NotificationService service;

    public DemoNotificationSeeder() {
        this(new NotificationDAO(), new NotificationService());
    }

    public DemoNotificationSeeder(NotificationDAO notificationDAO, NotificationService service) {
        this.notificationDAO = notificationDAO;
        this.service = service;
    }

    public void seedIfEmpty() {
        if (notificationDAO.count() > 0) {
            LOG.info("Notifications already exist, skipping seeding.");
            return;
        }
        LOG.info("Demo notifications seeded. " + service.checkCity().toMessage());
    }
}