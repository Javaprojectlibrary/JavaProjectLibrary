package com.library.model;

import com.library.exception.ItemNotAvailableException;

import java.time.Year;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Abstract root entity for all cataloged items in the library.
 * Implements {@link Borrowable} and {@link Comparable} (natural ordering by title).
 */
public abstract class LibraryItem implements Borrowable, Comparable<LibraryItem> {

    private static int idCounter = 1000;

    private final String id;
    private String title;
    private int publicationYear;
    private boolean available;
    private int borrowCount;
    private final Set<String> tags;

    /**
     * Convenience constructor that auto-generates a unique item ID and initializes default status.
     */
    protected LibraryItem(String title, int publicationYear, Set<String> tags) {
        this(generateNextId(), title, publicationYear, true, 0, tags);
    }

    /**
     * Full constructor used both by constructor chaining and CSV persistence reconstruction.
     */
    protected LibraryItem(
            String id,
            String title,
            int publicationYear,
            boolean available,
            int borrowCount,
            Set<String> tags) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID must not be empty.");
        }
        validateTitle(title);
        validatePublicationYear(publicationYear);
        if (borrowCount < 0) {
            throw new IllegalArgumentException("Borrow count cannot be negative.");
        }

        this.id = id.trim();
        this.title = title.trim();
        this.publicationYear = publicationYear;
        this.available = available;
        this.borrowCount = borrowCount;
        this.tags = new LinkedHashSet<>();
        if (tags != null) {
            for (String tag : tags) {
                if (tag != null && !tag.trim().isEmpty()) {
                    this.tags.add(tag.trim().toLowerCase());
                }
            }
        }
        syncIdCounter(this.id);
    }

    private static String generateNextId() {
        idCounter++;
        return "ITM-" + idCounter;
    }

    /**
     * Keeps the static ID counter ahead of any IDs loaded from persistent storage.
     */
    public static void syncIdCounter(String existingId) {
        if (existingId != null && existingId.startsWith("ITM-")) {
            try {
                int numericPart = Integer.parseInt(existingId.substring(4));
                if (numericPart > idCounter) {
                    idCounter = numericPart;
                }
            } catch (NumberFormatException ignored) {
                // Non-numeric custom IDs do not affect the sequential counter.
            }
        }
    }

    private static void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title must not be null or blank.");
        }
    }

    private static void validatePublicationYear(int publicationYear) {
        int maxAllowedYear = Year.now().getValue() + 1;
        if (publicationYear < 1000 || publicationYear > maxAllowedYear) {
            throw new IllegalArgumentException(
                    "Publication year must be between 1000 and " + maxAllowedYear + ".");
        }
    }

    public abstract int getLoanPeriodDays();

    public abstract String getCategory();

    public abstract String getDetails();

    public abstract String toCsvRow();

    @Override
    public void borrowItem() throws ItemNotAvailableException {
        if (!available) {
            throw new ItemNotAvailableException(
                    "Item [" + id + "] '" + title + "' is currently unavailable.");
        }
        this.available = false;
        this.borrowCount++;
    }

    @Override
    public void returnItem() {
        this.available = true;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    /**
     * Checks whether this item matches a case-insensitive search query.
     * Subclasses override this method to extend matching to subtype-specific fields.
     */
    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String normalized = query.trim().toLowerCase();
        if (id.toLowerCase().contains(normalized)
                || title.toLowerCase().contains(normalized)
                || getCategory().toLowerCase().contains(normalized)) {
            return true;
        }
        return tags.stream().anyMatch(tag -> tag.contains(normalized));
    }

    @Override
    public int compareTo(LibraryItem other) {
        int titleCmp = this.title.compareToIgnoreCase(other.title);
        if (titleCmp != 0) {
            return titleCmp;
        }
        return this.id.compareToIgnoreCase(other.id);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        validateTitle(title);
        this.title = title.trim();
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        validatePublicationYear(publicationYear);
        this.publicationYear = publicationYear;
    }

    public int getBorrowCount() {
        return borrowCount;
    }

    public Set<String> getTags() {
        return Collections.unmodifiableSet(tags);
    }

    public void addTag(String tag) {
        if (tag != null && !tag.trim().isEmpty()) {
            tags.add(tag.trim().toLowerCase());
        }
    }

    public boolean removeTag(String tag) {
        if (tag == null) {
            return false;
        }
        return tags.remove(tag.trim().toLowerCase());
    }

    protected String formatTagsForCsv() {
        return tags.stream().collect(Collectors.joining(";"));
    }

    protected static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof LibraryItem)) {
            return false;
        }
        LibraryItem other = (LibraryItem) obj;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        String status = available ? "AVAILABLE" : "BORROWED";
        return String.format(
                "[%s] %-8s | %-30s (%d) | %-9s | Borrows: %2d | %s | Tags: %s",
                id, getCategory(), title, publicationYear, status, borrowCount, getDetails(), tags);
    }
}
