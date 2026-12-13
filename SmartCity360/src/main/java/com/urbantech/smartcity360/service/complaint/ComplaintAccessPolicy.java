package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.dto.LoggedInUser;
import com.urbantech.smartcity360.model.ComplaintEntity;
import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.EscalationStatus;
import com.urbantech.smartcity360.model.enums.UserRole;

public class ComplaintAccessPolicy {

    public boolean canView(LoggedInUser user, ComplaintEntity complaint) {
        return switch (user.getRole()) {
            case RESIDENT -> complaint.getCitizen().getId().equals(user.getId());
            case ADMIN, CITY_MANAGER -> true;
            case SUPERVISOR -> complaint.getCurrentLevel().isAtMost(EscalationLevel.SUPERVISOR);
            case FIELD_STAFF -> complaint.getCurrentLevel() == EscalationLevel.LOCAL_STAFF;
        };
    }

    public boolean canAct(LoggedInUser user, ComplaintEntity complaint) {
        if (user.getRole() == UserRole.ADMIN) {
            return true;
        }
        return EscalationLevel.forRole(user.getRole())
                .map(level -> level == complaint.getCurrentLevel())
                .orElse(false);
    }

    public boolean canClose(LoggedInUser user, ComplaintEntity complaint) {
        return user.getRole() == UserRole.RESIDENT
                && complaint.getCitizen().getId().equals(user.getId())
                && complaint.getStatus() == EscalationStatus.RESOLVED;
    }
}