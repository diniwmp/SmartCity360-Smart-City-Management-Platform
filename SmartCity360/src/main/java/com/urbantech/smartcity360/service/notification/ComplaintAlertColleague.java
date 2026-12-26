// Mediator : Concrete Colleague
package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.dao.ComplaintDAO;
import com.urbantech.smartcity360.model.ComplaintEntity;
import com.urbantech.smartcity360.model.enums.AlertType;
import com.urbantech.smartcity360.model.enums.SeverityLevel;

public class ComplaintAlertColleague extends AlertColleague implements AlertScanner {

    private final ComplaintDAO complaintDAO;

    public ComplaintAlertColleague(NotificationMediator mediator) {
        this(mediator, new ComplaintDAO());
    }

    public ComplaintAlertColleague(NotificationMediator mediator, ComplaintDAO complaintDAO) {
        super(mediator);
        this.complaintDAO = complaintDAO;
    }

    @Override
    public String sourceName() {
        return "Complaints";
    }

    @Override
    public int scan() {
        int raised = 0;
        for (ComplaintEntity complaint : complaintDAO.findAllWithDetails()) {
            boolean serious = complaint.getSeverity().compareTo(SeverityLevel.HIGH) >= 0;
            if (complaint.getStatus().isOpen() && serious) {
                Alert alert = new Alert(AlertType.COMPLAINT, complaint.getSeverity(),
                        complaint.getSeverity().getLabel() + " complaint: " + complaint.getTitle(),
                        String.format("%s (%s): %s. Now with %s.", complaint.getReferenceNo(),
                                complaint.getZone() == null ? "no location" : complaint.getZone().getName(),
                                complaint.getTitle(), complaint.getCurrentLevel().getLabel()),
                        complaint.getReferenceNo() + "@" + complaint.getCurrentLevel().name());
                if (raise(alert)) {
                    raised++;
                }
            }
        }
        return raised;
    }
}