// Mediator : Concrete Colleague
package com.urbantech.smartcity360.service.notification;

public class ManualAlertColleague extends AlertColleague {

    public ManualAlertColleague(NotificationMediator mediator) {
        super(mediator);
    }

    @Override
    public String sourceName() {
        return "Control room";
    }

    public int send(Alert alert) {
        return publish(alert);
    }
}