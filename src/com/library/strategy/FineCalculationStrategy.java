package com.library.strategy;

/**
 * Strategy interface for calculating overdue fines.
 * Different member tiers can apply different daily rates or grace periods
 * without conditional branching in the service layer.
 */
public interface FineCalculationStrategy {

    /**
     * Calculates the total fine amount for a given number of overdue days.
     *
     * @param overdueDays number of days past the due date
     * @return calculated fine in dollars (never negative)
     */
    double calculateFine(long overdueDays);

    /**
     * Returns a human-readable description of this fine strategy.
     *
     * @return strategy name and rate summary
     */
    String getStrategyName();
}
