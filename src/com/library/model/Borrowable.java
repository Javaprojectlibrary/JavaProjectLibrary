package com.library.model;

import com.library.exception.ItemNotAvailableException;

/**
 * Contract for any library resource that can be borrowed and returned.
 */
public interface Borrowable {

    /**
     * Marks this item as borrowed if it is currently available.
     *
     * @throws ItemNotAvailableException if the item is already checked out
     */
    void borrowItem() throws ItemNotAvailableException;

    /**
     * Marks this item as returned and available for future loans.
     */
    void returnItem();

    /**
     * Checks whether this item is currently available to be borrowed.
     *
     * @return true if available, false otherwise
     */
    boolean isAvailable();
}
