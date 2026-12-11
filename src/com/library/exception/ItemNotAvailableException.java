package com.library.exception;

/**
 * Thrown when a member attempts to borrow an item that is currently checked out.
 */
public class ItemNotAvailableException extends Exception {

    private static final long serialVersionUID = 1L;

    public ItemNotAvailableException(String message) {
        super(message);
    }

    public ItemNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
