// Interpreter:Non-Terminal Expression 3
package com.urbantech.smartcity360.service.policy;

public class NotLogicExpression implements PolicyExpression {

    private final PolicyExpression operand;

    public NotLogicExpression(PolicyExpression operand) {
        this.operand = operand;
    }

    @Override
    public boolean interpret(PolicyEvaluationContext context) {
        return !operand.interpret(context);
    }

    @Override
    public String describe() {
        return "NOT " + operand.describeAsOperand();
    }

    @Override
    public boolean isCompound() {
        return true;
    }
}