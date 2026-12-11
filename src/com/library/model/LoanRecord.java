package com.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Represents a borrowing transaction between a {@link Member} and a {@link LibraryItem}.
 */
public class LoanRecord {

    private static int idCounter = 5000;

    private final String loanId;
    private final String itemId;
    private final String memberId;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private double fineAmount;

    /**
     * Constructor for creating a new active loan with an auto-generated Loan ID.
     */
    public LoanRecord(String itemId, String memberId, LocalDate borrowDate, LocalDate dueDate) {
        this(generateNextId(), itemId, memberId, borrowDate, dueDate, null, 0.0);
    }

    /**
     * Full constructor used for constructor chaining and loading records from CSV storage.
     */
    public LoanRecord(
            String loanId,
            String itemId,
            String memberId,
            LocalDate borrowDate,
            LocalDate dueDate,
            LocalDate returnDate,
            double fineAmount) {
        if (loanId == null || loanId.trim().isEmpty()) {
            throw new IllegalArgumentException("Loan ID must not be blank.");
        }
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID must not be blank.");
        }
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID must not be blank.");
        }
        if (borrowDate == null || dueDate == null) {
            throw new IllegalArgumentException("Borrow date and due date must not be null.");
        }
        if (dueDate.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Due date cannot be earlier than borrow date.");
        }
        if (fineAmount < 0.0) {
            throw new IllegalArgumentException("Fine amount cannot be negative.");
        }

        this.loanId = loanId.trim();
        this.itemId = itemId.trim();
        this.memberId = memberId.trim();
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
        syncIdCounter(this.loanId);
    }

    private static String generateNextId() {
        idCounter++;
        return "LN-" + idCounter;
    }

    /**
     * Synchronizes the static loan ID counter when loading existing records.
     */
    public static void syncIdCounter(String existingId) {
        if (existingId != null && existingId.startsWith("LN-")) {
            try {
                int numericPart = Integer.parseInt(existingId.substring(3));
                if (numericPart > idCounter) {
                    idCounter = numericPart;
                }
            } catch (NumberFormatException ignored) {
                // Ignore custom non-numeric IDs.
            }
        }
    }

    public String getLoanId() {
        return loanId;
    }

    public String getItemId() {
        return itemId;
    }

    public String getMemberId() {
        return memberId;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isActiveOverdue(LocalDate referenceDate) {
        return returnDate == null && referenceDate.isAfter(dueDate);
    }

    public long getOverdueDays(LocalDate referenceDate) {
        LocalDate effectiveDate = (returnDate != null) ? returnDate : referenceDate;
        long days = ChronoUnit.DAYS.between(dueDate, effectiveDate);
        return Math.max(0L, days);
    }

    public void markReturned(LocalDate returnDate, double fineAmount) {
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null.");
        }
        if (fineAmount < 0.0) {
            throw new IllegalArgumentException("Fine amount cannot be negative.");
        }
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }

    public String toCsvRow() {
        return String.join(
                ",",
                loanId,
                itemId,
                memberId,
                borrowDate.toString(),
                dueDate.toString(),
                returnDate == null ? "" : returnDate.toString(),
                String.format(java.util.Locale.US, "%.2f", fineAmount));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof LoanRecord)) {
            return false;
        }
        LoanRecord other = (LoanRecord) obj;
        return Objects.equals(loanId, other.loanId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(loanId);
    }

    @Override
    public String toString() {
        String status = isReturned()
                ? "RETURNED (" + returnDate + ")"
                : (isActiveOverdue(LocalDate.now()) ? "OVERDUE" : "ACTIVE");
        return String.format(
                java.util.Locale.US,
                "[%s] Item: %s | Member: %s | Borrowed: %s | Due: %s | Status: %-21s | Fine: $%.2f",
                loanId, itemId, memberId, borrowDate, dueDate, status, fineAmount);
    }
}
