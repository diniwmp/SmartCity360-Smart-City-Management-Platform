// Interpreter:Terminal Expression 2
package com.urbantech.smartcity360.service.policy;

import java.time.LocalTime;

public class TimeRangeExpression implements PolicyExpression {

    private final LocalTime start;
    private final LocalTime end;

    public TimeRangeExpression(LocalTime start, LocalTime end) {
        this.start = start;
        this.end = end;
    }

    @Override
    public boolean interpret(PolicyEvaluationContext context) {
        LocalTime now = context.getTime();
        boolean crossesMidnight = start.isAfter(end);
        boolean inside = crossesMidnight
                ? !now.isBefore(start) || !now.isAfter(end)
                : !now.isBefore(start) && !now.isAfter(end);
        context.record(describe(), inside, "The time is " + now);
        return inside;
    }

    @Override
    public String describe() {
        return "TIME BETWEEN " + start + " AND " + end;
    }
}