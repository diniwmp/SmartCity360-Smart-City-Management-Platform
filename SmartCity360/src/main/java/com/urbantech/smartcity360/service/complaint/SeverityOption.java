package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SeverityOption {
    private final SeverityLevel severity;
    private final EscalationLevel route;
}