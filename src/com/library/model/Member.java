package com.library.model;

import com.library.exception.LoanLimitExceededException;
import com.library.strategy.FineCalculationStrategy;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Intermediate abstract class representing a registered library member.
 * Level 2 of Hierarchy #2: Person -> Member -> StudentMember / StaffMember.
 */
public abstract class Member extends Person {

    private static int idCounter = 100;

    private int maxBorrowLimit;
    private final Set<String> activeLoanIds;

    protected Member(String name, String email, int maxBorrowLimit) {
        this(generateNextId(), name, email, maxBorrowLimit, Collections.emptySet());
    }

    protected Member(
            String id,
            String name,
            String email,
            int maxBorrowLimit,
            Set<String> activeLoanIds) {
        super(id, name, email);
        if (maxBorrowLimit <= 0) {
            throw new IllegalArgumentException("Max borrow limit must be greater than zero.");
        }
        this.maxBorrowLimit = maxBorrowLimit;
        this.activeLoanIds = new LinkedHashSet<>();
        if (activeLoanIds != null) {
            for (String loanId : activeLoanIds) {
                if (loanId != null && !loanId.trim().isEmpty()) {
                    this.activeLoanIds.add(loanId.trim());
                }
            }
        }
        syncIdCounter(id.trim());
    }

    private static String generateNextId() {
        idCounter++;
        return "MEM-" + idCounter;
    }

    /**
     * Keeps the static member ID counter synchronized with loaded CSV records.
     */
    public static void syncIdCounter(String existingId) {
        if (existingId != null && existingId.startsWith("MEM-")) {
            try {
                int numericPart = Integer.parseInt(existingId.substring(4));
                if (numericPart > idCounter) {
                    idCounter = numericPart;
                }
            } catch (NumberFormatException ignored) {
                // Non-numeric custom IDs do not alter counter.
            }
        }
    }

    public abstract String getMemberType();

    public abstract FineCalculationStrategy getFineStrategy();

    public abstract String getDetails();

    public abstract String toCsvRow();

    public int getMaxBorrowLimit() {
        return maxBorrowLimit;
    }

    protected void setMaxBorrowLimit(int maxBorrowLimit) {
        if (maxBorrowLimit <= 0) {
            throw new IllegalArgumentException("Max borrow limit must be greater than zero.");
        }
        this.maxBorrowLimit = maxBorrowLimit;
    }

    public Set<String> getActiveLoanIds() {
        return Collections.unmodifiableSet(activeLoanIds);
    }

    public int getActiveLoanCount() {
        return activeLoanIds.size();
    }

    public boolean canBorrowMore() {
        return activeLoanIds.size() < maxBorrowLimit;
    }

    public void addActiveLoan(String loanId) throws LoanLimitExceededException {
        if (!canBorrowMore()) {
            throw new LoanLimitExceededException(
                    "Member [" + getId() + "] " + getName() + " has reached the borrow limit of "
                            + maxBorrowLimit + " items.");
        }
        if (loanId == null || loanId.trim().isEmpty()) {
            throw new IllegalArgumentException("Loan ID must not be empty.");
        }
        activeLoanIds.add(loanId.trim());
    }

    public void removeActiveLoan(String loanId) {
        if (loanId != null) {
            activeLoanIds.remove(loanId.trim());
        }
    }

    protected String formatActiveLoansForCsv() {
        return activeLoanIds.stream().collect(Collectors.joining(";"));
    }

    @Override
    public String toString() {
        return String.format(
                "[%s] %-7s | %-20s | %-26s | Loans: %d/%d | Fine Policy: %s | %s",
                getId(),
                getMemberType(),
                getName(),
                getEmail(),
                activeLoanIds.size(),
                maxBorrowLimit,
                getFineStrategy().getStrategyName(),
                getDetails());
    }
}
