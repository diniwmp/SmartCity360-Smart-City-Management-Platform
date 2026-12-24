package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.util.AppConstants;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AlertMonitor {

    private static final Logger LOG = Logger.getLogger(AlertMonitor.class.getName());
    private static final String THREAD_NAME = "alert-monitor";

    private ScheduledExecutorService scheduler;

    public synchronized void start() {
        if (scheduler != null) {
            return;
        }
        NotificationService service = new NotificationService();
        scheduler = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, THREAD_NAME);
            thread.setDaemon(true);
            return thread;
        });
        scheduler.scheduleWithFixedDelay(() -> runOnce(service),
                AppConstants.ALERT_SCAN_INITIAL_DELAY_SECONDS, AppConstants.ALERT_SCAN_INTERVAL_SECONDS, TimeUnit.SECONDS);
        LOG.info("Alert monitor started (every " + AppConstants.ALERT_SCAN_INTERVAL_SECONDS + " seconds).");
    }

    private void runOnce(NotificationService service) {
        try {
            ScanSummary summary = service.checkCity();
            if (summary.getTotal() > 0) {
                LOG.info(summary.toMessage());
            }
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Alert monitor check failed", e);
        }
    }

    public synchronized void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }
}