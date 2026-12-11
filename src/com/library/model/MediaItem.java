package com.library.model;

import java.util.Set;

/**
 * Intermediate abstract class representing audiovisual media resources.
 * Level 2 of Hierarchy #1: LibraryItem -> MediaItem -> DVD.
 */
public abstract class MediaItem extends LibraryItem {

    private int durationMinutes;

    protected MediaItem(
            String title,
            int publicationYear,
            Set<String> tags,
            int durationMinutes) {
        super(title, publicationYear, tags);
        setDurationMinutes(durationMinutes);
    }

    protected MediaItem(
            String id,
            String title,
            int publicationYear,
            boolean available,
            int borrowCount,
            Set<String> tags,
            int durationMinutes) {
        super(id, title, publicationYear, available, borrowCount, tags);
        setDurationMinutes(durationMinutes);
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public final void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be greater than zero minutes.");
        }
        this.durationMinutes = durationMinutes;
    }
}
