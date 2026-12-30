// Interpreter:Context
package com.urbantech.smartcity360.service.policy;

import com.urbantech.smartcity360.exception.PolicyEvaluationException;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;


public class PolicyEvaluationContext {

    private final Map<PolicyVariable, Double> values = new EnumMap<>(PolicyVariable.class);
    private final LocalTime time;
    private final List<EvaluationStep> trace = new ArrayList<>();

    public PolicyEvaluationContext(Map<PolicyVariable, Double> values, LocalTime time) {
        this.values.putAll(values);
        this.time = time;
    }

    public double valueOf(PolicyVariable variable) {
        Double value = values.get(variable);
        if (value == null) {
            throw new PolicyEvaluationException("A value for \"" + variable.getLabel() + "\" is needed to check this rule.");
        }
        return value;
    }

    public LocalTime getTime() {
        if (time == null) {
            throw new PolicyEvaluationException("The time of day is needed to check this rule.");
        }
        return time;
    }

    public void record(String description, boolean met, String detail) {
        trace.add(new EvaluationStep(description, met, detail));
    }

    public List<EvaluationStep> getTrace() {
        return List.copyOf(trace);
    }
}