package com.urbantech.smartcity360.service.policy;

import java.util.Arrays;
import java.util.Optional;

public enum ComparisonOperator {
    GREATER(">"),
    GREATER_OR_EQUAL(">="),
    LESS("<"),
    LESS_OR_EQUAL("<="),
    EQUAL("="),
    NOT_EQUAL("!=");

    private static final double TOLERANCE = 1e-9;

    private final String symbol;

    ComparisonOperator(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public boolean test(double actual, double limit) {
        return switch (this) {
            case GREATER -> actual > limit;
            case GREATER_OR_EQUAL -> actual >= limit;
            case LESS -> actual < limit;
            case LESS_OR_EQUAL -> actual <= limit;
            case EQUAL -> Math.abs(actual - limit) < TOLERANCE;
            case NOT_EQUAL -> Math.abs(actual - limit) >= TOLERANCE;
        };
    }

    public static Optional<ComparisonOperator> fromSymbol(String symbol) {
        String normalized = "==".equals(symbol) ? "=" : symbol;
        return Arrays.stream(values()).filter(operator -> operator.symbol.equals(normalized)).findFirst();
    }
}