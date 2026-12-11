package com.library.exception;

/**
 * Thrown when a member attempts to borrow more items than their allowed limit.
 */
public class LoanLimitExceededException extends Exception {

    private static final long serialVersionUID = 1L;

    public LoanLimitExceededException(String message) {
        super(message);
    }

    public LoanLimitExceededException(String message, Throwable cause) {
        super(message, cause);
    }
}
