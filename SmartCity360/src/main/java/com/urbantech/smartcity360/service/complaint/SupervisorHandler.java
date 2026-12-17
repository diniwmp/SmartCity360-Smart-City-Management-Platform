package com.urbantech.smartcity360.service.complaint;
// Chain of Responsibility :ConcreteHandler 2
import com.urbantech.smartcity360.model.enums.EscalationLevel;

public class SupervisorHandler extends ComplaintEscalationHandler {

    @Override
    public EscalationLevel level() {
        return EscalationLevel.SUPERVISOR;
    }

    @Override
    protected String acceptanceNote(EscalationRequest request) {
        return "Supervisor took over: this needs supervisor-level action.";
    }
}