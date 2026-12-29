//Interpreter:Terminal Expression 1
package com.urbantech.smartcity360.service.policy;


public class ComparisonExpression implements PolicyExpression {

    private final PolicyVariable variable;
    private final ComparisonOperator operator;
    private final double limit;

    public ComparisonExpression(PolicyVariable variable, ComparisonOperator operator, double limit) {
        this.variable = variable;
        this.operator = operator;
        this.limit = limit;
    }

    @Override
    public boolean interpret(PolicyEvaluationContext context) {
        double actual = context.valueOf(variable);
        boolean result = operator.test(actual, limit);
        context.record(describe(), result,
                variable.getLabel() + " is " + format(actual) + " " + variable.getUnit());
        return result;
    }

    @Override
    public String describe() {
        return variable.name() + " " + operator.getSymbol() + " " + format(limit);
    }

    private static String format(double number) {
        return number == Math.rint(number) ? String.valueOf((long) number) : String.valueOf(number);
    }
}