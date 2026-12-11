package com.library.model;

import java.util.Set;

/**
 * Concrete printed item representing a book.
 * Level 3 of Hierarchy #1: LibraryItem -> PrintedItem -> Book.
 */
public class Book extends PrintedItem {

    private static final int LOAN_PERIOD_DAYS = 14;

    private String author;
    private String isbn;
    private String genre;

    public Book(
            String title,
            int publicationYear,
            Set<String> tags,
            int pages,
            String publisher,
            String author,
            String isbn,
            String genre) {
        super(title, publicationYear, tags, pages, publisher);
        setAuthor(author);
        setIsbn(isbn);
        setGenre(genre);
    }

    public Book(
            String id,
            String title,
            int publicationYear,
            boolean available,
            int borrowCount,
            Set<String> tags,
            int pages,
            String publisher,
            String author,
            String isbn,
            String genre) {
        super(id, title, publicationYear, available, borrowCount, tags, pages, publisher);
        setAuthor(author);
        setIsbn(isbn);
        setGenre(genre);
    }

    public String getAuthor() {
        return author;
    }

    public final void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author must not be blank.");
        }
        this.author = author.trim();
    }

    public String getIsbn() {
        return isbn;
    }

    public final void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN must not be blank.");
        }
        this.isbn = isbn.trim();
    }

    public String getGenre() {
        return genre;
    }

    public final void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre must not be blank.");
        }
        this.genre = genre.trim();
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    @Override
    public String getCategory() {
        return "Book";
    }

    @Override
    public String getDetails() {
        return String.format(
                "Author: %s, ISBN: %s, Genre: %s, %d pp., Pub: %s",
                author, isbn, genre, getPages(), getPublisher());
    }

    @Override
    public boolean matchesQuery(String query) {
        if (super.matchesQuery(query)) {
            return true;
        }
        String normalized = query.trim().toLowerCase();
        return author.toLowerCase().contains(normalized)
                || isbn.toLowerCase().contains(normalized)
                || genre.toLowerCase().contains(normalized);
    }

    @Override
    public String toCsvRow() {
        return String.join(
                ",",
                "BOOK",
                escapeCsv(getId()),
                escapeCsv(getTitle()),
                String.valueOf(getPublicationYear()),
                String.valueOf(isAvailable()),
                String.valueOf(getBorrowCount()),
                escapeCsv(formatTagsForCsv()),
                String.valueOf(getPages()),
                escapeCsv(getPublisher()),
                escapeCsv(author),
                escapeCsv(isbn),
                escapeCsv(genre));
    }
}
