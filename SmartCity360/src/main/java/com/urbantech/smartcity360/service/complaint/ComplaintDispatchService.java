// chain of Responsibility : Client

package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.model.enums.EscalationLevel;
import com.urbantech.smartcity360.model.enums.SeverityLevel;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ComplaintDispatchService {

    private final List<ComplaintEscalationHandler> path;
    private final Map<EscalationLevel, ComplaintEscalationHandler> handlersByLevel = new EnumMap<>(EscalationLevel.class);

    public ComplaintDispatchService() {
        this(List.of(new LocalStaffHandler(), new SupervisorHandler(), new CityManagerHandler()));
    }

    public ComplaintDispatchService(List<ComplaintEscalationHandler> path) {
        if (path.isEmpty()) {
            throw new IllegalArgumentException("The escalation path needs at least one handler.");
        }
        this.path = List.copyOf(path);

        for (int i = 0; i < path.size() - 1; i++) {
            path.get(i).setNext(path.get(i + 1));
        }
        path.get(path.size() - 1).setNext(null);
        path.forEach(handler -> handlersByLevel.put(handler.level(), handler));
    }

    public void route(EscalationRequest request) {
        path.get(0).handle(request);
    }

    public void routeFrom(EscalationLevel level, EscalationRequest request) {
        handlersByLevel.get(level).handle(request);
    }

    public EscalationLevel previewLevel(SeverityLevel severity) {
        return path.stream()
                .filter(handler -> handler.accepts(severity))
                .findFirst()
                .map(ComplaintEscalationHandler::level)
                .orElseThrow(() -> new IllegalStateException("No handler accepts " + severity));
    }
}