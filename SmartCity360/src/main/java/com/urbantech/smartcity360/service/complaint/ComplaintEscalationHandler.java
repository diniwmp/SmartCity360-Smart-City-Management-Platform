// Chain of Responsibility :Handler
package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.exception.EscalationHandlingException;
import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.SeverityLevel;

public abstract class ComplaintEscalationHandler {

    //  HAS-A
    private ComplaintEscalationHandler next;

    public ComplaintEscalationHandler getNext() {
        return next;
    }

    public void setNext(ComplaintEscalationHandler next) {
        this.next = next;
    }

    public abstract EscalationLevel level();

    protected abstract String acceptanceNote(EscalationRequest request);

    public boolean accepts(SeverityLevel severity) {
        return level().canHandle(severity);
    }

    public final void handle(EscalationRequest request) {
        if (accepts(request.getSeverity())) {
            request.recordAccepted(level(), acceptanceNote(request));
        } else if (next != null) {
            request.recordPass(level(), next.level(), passNote(request));
            next.handle(request);
        } else {
            throw new EscalationHandlingException("No handler in the chain can process a "
                    + request.getSeverity().getLabel() + " severity complaint.");
        }
    }

    private String passNote(EscalationRequest request) {
        return String.format("%s severity is above %s authority (up to %s). Passed to %s.",
                request.getSeverity().getLabel(), level().getLabel(),
                level().getMaxSeverity().getLabel(), next.level().getLabel());
    }
}