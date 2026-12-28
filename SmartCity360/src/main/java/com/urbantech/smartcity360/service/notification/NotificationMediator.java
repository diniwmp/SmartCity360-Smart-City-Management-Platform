// Mediator : Mediator
package com.urbantech.smartcity360.service.notification;


public interface NotificationMediator {

    void registerChannel(ChannelColleague channel);

    int publish(Alert alert, AlertColleague source);
}