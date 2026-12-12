package com.urbantech.smartcity360.service.complaint;

import com.urbantech.smartcity360.model.enums.EscalationLevel;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ComplaintDetail {

    private final ComplaintRow row;
    private final String description;
    private final List<TimelineEntry> timeline;
    private final List<PathStep> pathSteps;

    public static ComplaintDetail of(ComplaintRow row, String description, List<TimelineEntry> timeline) {
        List<PathStep> steps = new ArrayList<>();
        for (EscalationLevel level : EscalationLevel.values()) {
            StepState state = level.compareTo(row.getLevel()) < 0 ? StepState.DONE
                    : level == row.getLevel() ? StepState.CURRENT : StepState.TODO;
            steps.add(new PathStep(level, state));
        }
        return new ComplaintDetail(row, description, timeline, steps);
    }

    public enum StepState { DONE, CURRENT, TODO }

    @Getter
    @AllArgsConstructor
    public static class PathStep {
        private final EscalationLevel level;
        private final StepState state;
    }
}