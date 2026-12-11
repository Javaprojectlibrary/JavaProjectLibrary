package com.library.strategy;

/**
 * Discounted fine calculation strategy for student members: $0.50 per overdue day.
 */
public class StudentDiscountFineStrategy implements FineCalculationStrategy {

    private static final double DAILY_RATE = 0.50;

    @Override
    public double calculateFine(long overdueDays) {
        if (overdueDays <= 0) {
            return 0.0;
        }
        return overdueDays * DAILY_RATE;
    }

    @Override
    public String getStrategyName() {
        return "Student Discount ($0.50/day)";
    }
}
