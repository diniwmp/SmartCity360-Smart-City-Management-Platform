//  Mediator : Colleague
package com.urbantech.smartcity360.service.notification;

public abstract class AlertColleague {

    protected final NotificationMediator mediator;

    protected AlertColleague(NotificationMediator mediator) {
        this.mediator = mediator;
    }

    public abstract String sourceName();

    protected int publish(Alert alert) {
        return mediator.publish(alert, this);
    }

    protected boolean raise(Alert alert) {
        return publish(alert) > 0;
    }
}