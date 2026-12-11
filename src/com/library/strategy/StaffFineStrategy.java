package com.library.strategy;

/**
 * Fine calculation strategy for staff members: $0.25 per overdue day
 * after a 3-day grace period.
 */
public class StaffFineStrategy implements FineCalculationStrategy {

    private static final double DAILY_RATE = 0.25;
    private static final long GRACE_PERIOD_DAYS = 3L;

    @Override
    public double calculateFine(long overdueDays) {
        long chargeableDays = overdueDays - GRACE_PERIOD_DAYS;
        if (chargeableDays <= 0) {
            return 0.0;
        }
        return chargeableDays * DAILY_RATE;
    }

    @Override
    public String getStrategyName() {
        return "Staff ($0.25/day, 3-day grace period)";
    }
}
