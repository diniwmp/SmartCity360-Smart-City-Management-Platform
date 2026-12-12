// Chain of Responsibility :ConcreteHandler 3
package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.SeverityLevel;


public class CityManagerHandler extends ComplaintEscalationHandler {

    @Override
    public EscalationLevel level() {
        return EscalationLevel.CITY_MANAGER;
    }

    @Override
    public boolean accepts(SeverityLevel severity) {
        return true;
    }

    @Override
    protected String acceptanceNote(EscalationRequest request) {
        return "City Manager is handling this as a priority.";
    }
}