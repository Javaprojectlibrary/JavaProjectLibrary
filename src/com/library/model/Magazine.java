package com.library.model;

import java.util.Set;

/**
 * Concrete printed item representing a periodical magazine.
 * Level 3 of Hierarchy #1: LibraryItem -> PrintedItem -> Magazine.
 */
public class Magazine extends PrintedItem {

    private static final int LOAN_PERIOD_DAYS = 7;

    private int issueNumber;
    private String month;

    public Magazine(
            String title,
            int publicationYear,
            Set<String> tags,
            int pages,
            String publisher,
            int issueNumber,
            String month) {
        super(title, publicationYear, tags, pages, publisher);
        setIssueNumber(issueNumber);
        setMonth(month);
    }

    public Magazine(
            String id,
            String title,
            int publicationYear,
            boolean available,
            int borrowCount,
            Set<String> tags,
            int pages,
            String publisher,
            int issueNumber,
            String month) {
        super(id, title, publicationYear, available, borrowCount, tags, pages, publisher);
        setIssueNumber(issueNumber);
        setMonth(month);
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public final void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be greater than zero.");
        }
        this.issueNumber = issueNumber;
    }

    public String getMonth() {
        return month;
    }

    public final void setMonth(String month) {
        if (month == null || month.trim().isEmpty()) {
            throw new IllegalArgumentException("Publication month must not be blank.");
        }
        this.month = month.trim();
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    @Override
    public String getCategory() {
        return "Magazine";
    }

    @Override
    public String getDetails() {
        return String.format(
                "Issue #%d (%s), %d pp., Pub: %s",
                issueNumber, month, getPages(), getPublisher());
    }

    @Override
    public boolean matchesQuery(String query) {
        if (super.matchesQuery(query)) {
            return true;
        }
        String normalized = query.trim().toLowerCase();
        return month.toLowerCase().contains(normalized)
                || String.valueOf(issueNumber).equals(normalized);
    }

    @Override
    public String toCsvRow() {
        return String.join(
                ",",
                "MAGAZINE",
                escapeCsv(getId()),
                escapeCsv(getTitle()),
                String.valueOf(getPublicationYear()),
                String.valueOf(isAvailable()),
                String.valueOf(getBorrowCount()),
                escapeCsv(formatTagsForCsv()),
                String.valueOf(getPages()),
                escapeCsv(getPublisher()),
                String.valueOf(issueNumber),
                escapeCsv(month),
                "");
    }
}
