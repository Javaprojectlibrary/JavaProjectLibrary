package com.library.model;

import java.util.Set;

/**
 * Intermediate abstract class representing printed library publications.
 * Level 2 of Hierarchy #1: LibraryItem -> PrintedItem -> Book / Magazine.
 */
public abstract class PrintedItem extends LibraryItem {

    private int pages;
    private String publisher;

    protected PrintedItem(
            String title,
            int publicationYear,
            Set<String> tags,
            int pages,
            String publisher) {
        super(title, publicationYear, tags);
        setPages(pages);
        setPublisher(publisher);
    }

    protected PrintedItem(
            String id,
            String title,
            int publicationYear,
            boolean available,
            int borrowCount,
            Set<String> tags,
            int pages,
            String publisher) {
        super(id, title, publicationYear, available, borrowCount, tags);
        setPages(pages);
        setPublisher(publisher);
    }

    public int getPages() {
        return pages;
    }

    public final void setPages(int pages) {
        if (pages <= 0) {
            throw new IllegalArgumentException("Page count must be greater than zero.");
        }
        this.pages = pages;
    }

    public String getPublisher() {
        return publisher;
    }

    public final void setPublisher(String publisher) {
        if (publisher == null || publisher.trim().isEmpty()) {
            throw new IllegalArgumentException("Publisher must not be blank.");
        }
        this.publisher = publisher.trim();
    }

    @Override
    public boolean matchesQuery(String query) {
        if (super.matchesQuery(query)) {
            return true;
        }
        String normalized = query.trim().toLowerCase();
        return publisher.toLowerCase().contains(normalized);
    }
}
