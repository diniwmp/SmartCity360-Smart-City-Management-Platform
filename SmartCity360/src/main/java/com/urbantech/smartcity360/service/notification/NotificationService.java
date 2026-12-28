package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.dao.NotificationDAO;
import com.urbantech.smartcity360.dao.UserDAO;
import com.urbantech.smartcity360.dto.AlertForm;
import com.urbantech.smartcity360.dto.LoggedInUser;
import com.urbantech.smartcity360.exception.ResourceNotFoundException;
import com.urbantech.smartcity360.exception.ValidationException;
import com.urbantech.smartcity360.model.enums.AlertType;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.model.enums.UserRole;
import com.urbantech.smartcity360.util.AppConstants;
import com.urbantech.smartcity360.util.InputParser;

import java.util.*;


public class NotificationService {

    private static final Set<UserRole> MANAGER_ROLES = EnumSet.of(UserRole.ADMIN, UserRole.CITY_MANAGER);
    private static final Object SCAN_LOCK = new Object();

    private final NotificationDAO notificationDAO;
    private final NotificationMediator mediator;
    private final List<AlertScanner> scanners;
    private final ManualAlertColleague manualSource;

    public NotificationService() {
        this(new NotificationDAO(), new UserDAO());
    }

    public NotificationService(NotificationDAO notificationDAO, UserDAO userDAO) {
        this.notificationDAO = notificationDAO;

        CityControlCenter controlCenter = new CityControlCenter(userDAO, notificationDAO);
        controlCenter.registerChannel(new DashboardChannelColleague(notificationDAO));
        controlCenter.registerChannel(new EmailChannelColleague(notificationDAO));
        controlCenter.registerChannel(new SmsChannelColleague(notificationDAO));
        this.mediator = controlCenter;

        this.scanners = List.of(
                new ComplaintAlertColleague(mediator),
                new BinOverflowAlertColleague(mediator),
                new EnergyAlertColleague(mediator),
                new SensorAlertColleague(mediator));
        this.manualSource = new ManualAlertColleague(mediator);
    }

    public boolean canManage(UserRole role) {
        return MANAGER_ROLES.contains(role);
    }


    public NotificationOverview getOverview(LoggedInUser user) {
        Long userId = user.getId();
        return new NotificationOverview(
                notificationDAO.countInbox(userId, true, null),
                notificationDAO.countInbox(userId, true, SeverityLevel.CRITICAL),
                notificationDAO.countInbox(userId, false, null),
                canManage(user.getRole()) ? notificationDAO.countDeliveries() : 0);
    }

    public List<NotificationRow> getInbox(LoggedInUser user, boolean unreadOnly) {
        return notificationDAO.findInbox(user.getId(), unreadOnly, AppConstants.INBOX_LIMIT).stream()
                .map(NotificationRow::of)
                .toList();
    }

    public List<DeliveryRow> getDeliveries() {
        return notificationDAO.findDeliveries(AppConstants.DELIVERY_LOG_LIMIT).stream()
                .map(DeliveryRow::of)
                .toList();
    }



    public void markRead(Long notificationId, LoggedInUser user) throws ResourceNotFoundException {
        if (notificationId == null || notificationDAO.markRead(notificationId, user.getId()) == 0) {
            throw new ResourceNotFoundException("Notification not found.");
        }
    }

    public int markAllRead(LoggedInUser user) {
        return notificationDAO.markAllRead(user.getId());
    }


    public ScanSummary checkCity() {
        synchronized (SCAN_LOCK) {
            Map<String, Integer> bySource = new LinkedHashMap<>();
            for (AlertScanner scanner : scanners) {
                bySource.put(scanner.sourceName(), scanner.scan());
            }
            return new ScanSummary(bySource);
        }
    }

    public int sendTestAlert(AlertForm form) throws ValidationException {
        List<String> errors = new ArrayList<>();

        AlertType type = parseEnum(AlertType.class, form.getAlertType());
        if (type == null) {
            errors.add("Select the alert type.");
        }
        SeverityLevel severity = parseEnum(SeverityLevel.class, form.getSeverity());
        if (severity == null) {
            errors.add("Select how serious the alert is.");
        }
        String title = InputParser.clean(form.getTitle());
        if (title.length() < AppConstants.ALERT_TITLE_MIN || title.length() > AppConstants.ALERT_TITLE_MAX) {
            errors.add(String.format("Title must be %d-%d characters.", AppConstants.ALERT_TITLE_MIN, AppConstants.ALERT_TITLE_MAX));
        }
        String message = InputParser.clean(form.getMessage());
        if (message.length() < AppConstants.ALERT_MESSAGE_MIN || message.length() > AppConstants.ALERT_MESSAGE_MAX) {
            errors.add(String.format("Message must be %d-%d characters.", AppConstants.ALERT_MESSAGE_MIN, AppConstants.ALERT_MESSAGE_MAX));
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return manualSource.send(new Alert(type, severity, title, message, null));
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String name) {
        try {
            return Enum.valueOf(type, InputParser.clean(name));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}