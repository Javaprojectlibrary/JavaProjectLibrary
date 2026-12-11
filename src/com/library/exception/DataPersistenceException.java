package com.library.exception;

/**
 * Thrown when saving or loading data from CSV persistence storage fails.
 */
public class DataPersistenceException extends Exception {

    private static final long serialVersionUID = 1L;

    public DataPersistenceException(String message) {
        super(message);
    }

    public DataPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
