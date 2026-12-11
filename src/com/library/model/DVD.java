package com.library.model;

import java.util.Set;

/**
 * Concrete media item representing a DVD film or documentary.
 * Level 3 of Hierarchy #1: LibraryItem -> MediaItem -> DVD.
 */
public class DVD extends MediaItem {

    private static final int LOAN_PERIOD_DAYS = 5;

    private String director;
    private String rating;

    public DVD(
            String title,
            int publicationYear,
            Set<String> tags,
            int durationMinutes,
            String director,
            String rating) {
        super(title, publicationYear, tags, durationMinutes);
        setDirector(director);
        setRating(rating);
    }

    public DVD(
            String id,
            String title,
            int publicationYear,
            boolean available,
            int borrowCount,
            Set<String> tags,
            int durationMinutes,
            String director,
            String rating) {
        super(id, title, publicationYear, available, borrowCount, tags, durationMinutes);
        setDirector(director);
        setRating(rating);
    }

    public String getDirector() {
        return director;
    }

    public final void setDirector(String director) {
        if (director == null || director.trim().isEmpty()) {
            throw new IllegalArgumentException("Director must not be blank.");
        }
        this.director = director.trim();
    }

    public String getRating() {
        return rating;
    }

    public final void setRating(String rating) {
        if (rating == null || rating.trim().isEmpty()) {
            throw new IllegalArgumentException("Rating must not be blank.");
        }
        this.rating = rating.trim().toUpperCase();
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    @Override
    public String getCategory() {
        return "DVD";
    }

    @Override
    public String getDetails() {
        return String.format(
                "Director: %s, Rating: %s, Duration: %d min",
                director, rating, getDurationMinutes());
    }

    @Override
    public boolean matchesQuery(String query) {
        if (super.matchesQuery(query)) {
            return true;
        }
        String normalized = query.trim().toLowerCase();
        return director.toLowerCase().contains(normalized)
                || rating.toLowerCase().contains(normalized);
    }

    @Override
    public String toCsvRow() {
        return String.join(
                ",",
                "DVD",
                escapeCsv(getId()),
                escapeCsv(getTitle()),
                String.valueOf(getPublicationYear()),
                String.valueOf(isAvailable()),
                String.valueOf(getBorrowCount()),
                escapeCsv(formatTagsForCsv()),
                String.valueOf(getDurationMinutes()),
                escapeCsv(director),
                escapeCsv(rating),
                "",
                "");
    }
}
