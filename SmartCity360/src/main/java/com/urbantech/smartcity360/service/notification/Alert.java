package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.model.enums.AlertType;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Alert {
    private final AlertType alertType;
    private final SeverityLevel severity;
    private final String title;
    private final String message;
    private final String sourceRef;

    public boolean hasSourceRef() {
        return sourceRef != null && !sourceRef.isBlank();
    }
}