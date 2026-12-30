//Interpreter:Abstract Expression

package com.urbantech.smartcity360.service.policy;


public interface PolicyExpression {

    boolean interpret(PolicyEvaluationContext context);

    String describe();

    default boolean isCompound() {
        return false;
    }

    default String describeAsOperand() {
        return isCompound() ? "(" + describe() + ")" : describe();
    }
}