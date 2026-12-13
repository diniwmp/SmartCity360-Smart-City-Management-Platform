package com.urbantech.smartcity360.service.complaint;
// Chain of Responsibility : Concrete Handler1
import com.urbantech.smartcity360.model.enums.EscalationLevel;

public class LocalStaffHandler extends ComplaintEscalationHandler {

    @Override
    public EscalationLevel level() {
        return EscalationLevel.LOCAL_STAFF;
    }

    @Override
    protected String acceptanceNote(EscalationRequest request) {
        return "Assigned to local field staff for on-site action.";
    }
}