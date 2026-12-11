package com.library.strategy;

/**
 * Standard fine calculation strategy: $1.00 per overdue day.
 */
public class StandardFineStrategy implements FineCalculationStrategy {

    private static final double DAILY_RATE = 1.00;

    @Override
    public double calculateFine(long overdueDays) {
        if (overdueDays <= 0) {
            return 0.0;
        }
        return overdueDays * DAILY_RATE;
    }

    @Override
    public String getStrategyName() {
        return "Standard ($1.00/day)";
    }
}
