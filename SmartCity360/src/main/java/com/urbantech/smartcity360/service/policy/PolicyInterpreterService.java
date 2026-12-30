// Interpreter:Client
package com.urbantech.smartcity360.service.policy;

import com.urbantech.smartcity360.exception.PolicyParseException;


public class PolicyInterpreterService {

    private final PolicyRuleParser parser;

    public PolicyInterpreterService() {
        this(new PolicyRuleParser());
    }

    public PolicyInterpreterService(PolicyRuleParser parser) {
        this.parser = parser;
    }

    public PolicyExpression parse(String ruleText) throws PolicyParseException {
        return parser.parse(ruleText);
    }

    public PolicyTestResult evaluate(String ruleText, PolicyEvaluationContext context) throws PolicyParseException {
        PolicyExpression expression = parser.parse(ruleText);
        boolean triggered = expression.interpret(context);
        return new PolicyTestResult(expression.describe(), triggered, context.getTrace());
    }
}