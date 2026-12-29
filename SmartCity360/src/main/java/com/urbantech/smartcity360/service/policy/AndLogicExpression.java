//Interpreter:Non-Terminal Expression 1
package com.urbantech.smartcity360.service.policy;


public class AndLogicExpression implements PolicyExpression {

    private final PolicyExpression left;
    private final PolicyExpression right;

    public AndLogicExpression(PolicyExpression left, PolicyExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(PolicyEvaluationContext context) {
        boolean leftResult = left.interpret(context);
        boolean rightResult = right.interpret(context);
        return leftResult && rightResult;
    }

    @Override
    public String describe() {
        return left.describeAsOperand() + " AND " + right.describeAsOperand();
    }

    @Override
    public boolean isCompound() {
        return true;
    }
}