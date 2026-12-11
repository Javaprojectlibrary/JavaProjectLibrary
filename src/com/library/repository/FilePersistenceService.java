package com.library.repository;

import com.library.exception.DataPersistenceException;
import com.library.model.Book;
import com.library.model.DVD;
import com.library.model.LibraryItem;
import com.library.model.LoanRecord;
import com.library.model.Magazine;
import com.library.model.Member;
import com.library.model.StaffMember;
import com.library.model.StudentMember;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Handles saving and loading library entities to and from CSV files using NIO.2 ({@link Path} and {@link Files}).
 * Gracefully recovers from missing or malformed rows and seeds realistic sample data on first run.
 */
public class FilePersistenceService {

    private static final String ITEMS_HEADER =
            "TYPE,ID,TITLE,YEAR,AVAILABLE,BORROW_COUNT,TAGS,ATTR1,ATTR2,ATTR3,ATTR4,ATTR5";
    private static final String MEMBERS_HEADER =
            "TYPE,ID,NAME,EMAIL,ACTIVE_LOANS,EXTRA";
    private static final String LOANS_HEADER =
            "LOAN_ID,ITEM_ID,MEMBER_ID,BORROW_DATE,DUE_DATE,RETURN_DATE,FINE_AMOUNT";

    private final Path dataDirectory;
    private final Path itemsFile;
    private final Path membersFile;
    private final Path loansFile;

    public FilePersistenceService(Path dataDirectory) {
        if (dataDirectory == null) {
            throw new IllegalArgumentException("Data directory path must not be null.");
        }
        this.dataDirectory = dataDirectory;
        this.itemsFile = dataDirectory.resolve("items.csv");
        this.membersFile = dataDirectory.resolve("members.csv");
        this.loansFile = dataDirectory.resolve("loans.csv");
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    /**
     * Loads existing CSV data into repositories, or seeds realistic demo data if no CSV files exist.
     *
     * @return true if sample seed data was initialized, false if loaded from existing CSV files
     */
    public boolean loadOrSeed(
            Repository<LibraryItem, String> itemRepo,
            Repository<Member, String> memberRepo,
            Repository<LoanRecord, String> loanRepo) {
        boolean anyFileExists = Files.exists(itemsFile)
                || Files.exists(membersFile)
                || Files.exists(loansFile);

        if (!anyFileExists) {
            seedSampleData(itemRepo, memberRepo, loanRepo);
            try {
                saveAll(itemRepo, memberRepo, loanRepo);
            } catch (DataPersistenceException e) {
                System.err.println("[Warning] Seeded data in memory, but initial CSV save failed: "
                        + e.getMessage());
            }
            return true;
        }

        loadItems(itemRepo);
        loadMembers(memberRepo);
        loadLoans(loanRepo);
        return false;
    }

    /**
     * Persists all items, members, and loan records to CSV files inside the data directory.
     */
    public void saveAll(
            Repository<LibraryItem, String> itemRepo,
            Repository<Member, String> memberRepo,
            Repository<LoanRecord, String> loanRepo) throws DataPersistenceException {
        try {
            Files.createDirectories(dataDirectory);
            saveItems(itemRepo);
            saveMembers(memberRepo);
            saveLoans(loanRepo);
        } catch (IOException e) {
            throw new DataPersistenceException(
                    "Failed to persist library data to directory '" + dataDirectory + "'.", e);
        }
    }

    private void saveItems(Repository<LibraryItem, String> itemRepo) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(itemsFile, StandardCharsets.UTF_8)) {
            writer.write(ITEMS_HEADER);
            writer.newLine();
            for (LibraryItem item : itemRepo.findAll()) {
                writer.write(item.toCsvRow());
                writer.newLine();
            }
        }
    }

    private void saveMembers(Repository<Member, String> memberRepo) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(membersFile, StandardCharsets.UTF_8)) {
            writer.write(MEMBERS_HEADER);
            writer.newLine();
            for (Member member : memberRepo.findAll()) {
                writer.write(member.toCsvRow());
                writer.newLine();
            }
        }
    }

    private void saveLoans(Repository<LoanRecord, String> loanRepo) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(loansFile, StandardCharsets.UTF_8)) {
            writer.write(LOANS_HEADER);
            writer.newLine();
            for (LoanRecord loan : loanRepo.findAll()) {
                writer.write(loan.toCsvRow());
                writer.newLine();
            }
        }
    }

    private void loadItems(Repository<LibraryItem, String> itemRepo) {
        if (!Files.exists(itemsFile)) {
            System.err.println("[Warning] items.csv not found; starting with empty catalog.");
            return;
        }
        int lineNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(itemsFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty() || lineNumber == 1 && line.startsWith("TYPE,")) {
                    continue;
                }
                try {
                    LibraryItem item = parseItemRow(parseCsvLine(line));
                    itemRepo.save(item.getId(), item);
                } catch (RuntimeException e) {
                    System.err.println("[Warning] Skipping corrupt items.csv row " + lineNumber
                            + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[Warning] Could not read items.csv: " + e.getMessage());
        }
    }

    private void loadMembers(Repository<Member, String> memberRepo) {
        if (!Files.exists(membersFile)) {
            System.err.println("[Warning] members.csv not found; starting with empty member list.");
            return;
        }
        int lineNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(membersFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty() || lineNumber == 1 && line.startsWith("TYPE,")) {
                    continue;
                }
                try {
                    Member member = parseMemberRow(parseCsvLine(line));
                    memberRepo.save(member.getId(), member);
                } catch (RuntimeException e) {
                    System.err.println("[Warning] Skipping corrupt members.csv row " + lineNumber
                            + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[Warning] Could not read members.csv: " + e.getMessage());
        }
    }

    private void loadLoans(Repository<LoanRecord, String> loanRepo) {
        if (!Files.exists(loansFile)) {
            System.err.println("[Warning] loans.csv not found; starting with empty loan history.");
            return;
        }
        int lineNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(loansFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty() || lineNumber == 1 && line.startsWith("LOAN_ID,")) {
                    continue;
                }
                try {
                    LoanRecord loan = parseLoanRow(parseCsvLine(line));
                    loanRepo.save(loan.getLoanId(), loan);
                } catch (RuntimeException e) {
                    System.err.println("[Warning] Skipping corrupt loans.csv row " + lineNumber
                            + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[Warning] Could not read loans.csv: " + e.getMessage());
        }
    }

    private LibraryItem parseItemRow(List<String> cols) {
        if (cols.size() < 10) {
            throw new IllegalArgumentException("Expected at least 10 columns.");
        }
        String type = cols.get(0).trim().toUpperCase();
        String id = cols.get(1);
        String title = cols.get(2);
        int year = Integer.parseInt(cols.get(3).trim());
        boolean available = Boolean.parseBoolean(cols.get(4).trim());
        int borrowCount = Integer.parseInt(cols.get(5).trim());
        Set<String> tags = parseSemicolonSet(cols.get(6));

        switch (type) {
            case "BOOK":
                if (cols.size() < 12) {
                    throw new IllegalArgumentException("Book row requires 12 columns.");
                }
                return new Book(
                        id,
                        title,
                        year,
                        available,
                        borrowCount,
                        tags,
                        Integer.parseInt(cols.get(7).trim()),
                        cols.get(8),
                        cols.get(9),
                        cols.get(10),
                        cols.get(11));
            case "MAGAZINE":
                if (cols.size() < 11) {
                    throw new IllegalArgumentException("Magazine row requires 11 columns.");
                }
                return new Magazine(
                        id,
                        title,
                        year,
                        available,
                        borrowCount,
                        tags,
                        Integer.parseInt(cols.get(7).trim()),
                        cols.get(8),
                        Integer.parseInt(cols.get(9).trim()),
                        cols.get(10));
            case "DVD":
                return new DVD(
                        id,
                        title,
                        year,
                        available,
                        borrowCount,
                        tags,
                        Integer.parseInt(cols.get(7).trim()),
                        cols.get(8),
                        cols.get(9));
            default:
                throw new IllegalArgumentException("Unknown item type: " + type);
        }
    }

    private Member parseMemberRow(List<String> cols) {
        if (cols.size() < 6) {
            throw new IllegalArgumentException("Member row requires 6 columns.");
        }
        String type = cols.get(0).trim().toUpperCase();
        String id = cols.get(1);
        String name = cols.get(2);
        String email = cols.get(3);
        Set<String> activeLoanIds = parseSemicolonSet(cols.get(4));
        String extra = cols.get(5);

        switch (type) {
            case "STUDENT":
                return new StudentMember(id, name, email, activeLoanIds, extra);
            case "STAFF":
                return new StaffMember(id, name, email, activeLoanIds, extra);
            default:
                throw new IllegalArgumentException("Unknown member type: " + type);
        }
    }

    private LoanRecord parseLoanRow(List<String> cols) {
        if (cols.size() < 7) {
            throw new IllegalArgumentException("Loan row requires 7 columns.");
        }
        String loanId = cols.get(0);
        String itemId = cols.get(1);
        String memberId = cols.get(2);
        LocalDate borrowDate = LocalDate.parse(cols.get(3).trim());
        LocalDate dueDate = LocalDate.parse(cols.get(4).trim());
        String returnDateRaw = cols.get(5).trim();
        LocalDate returnDate = returnDateRaw.isEmpty() ? null : LocalDate.parse(returnDateRaw);
        double fineAmount = Double.parseDouble(cols.get(6).trim());

        return new LoanRecord(loanId, itemId, memberId, borrowDate, dueDate, returnDate, fineAmount);
    }

    private Set<String> parseSemicolonSet(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> result = new LinkedHashSet<>();
        for (String token : raw.split(";")) {
            if (!token.trim().isEmpty()) {
                result.add(token.trim());
            }
        }
        return result;
    }

    /**
     * Parses a single RFC-4180 compliant CSV line supporting quoted fields and escaped quotes.
     */
    static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private void seedSampleData(
            Repository<LibraryItem, String> itemRepo,
            Repository<Member, String> memberRepo,
            Repository<LoanRecord, String> loanRepo) {
        LocalDate today = LocalDate.now();

        // Seed Books (Hierarchy #1: LibraryItem -> PrintedItem -> Book)
        LibraryItem book1 = new Book(
                "ITM-1001",
                "Clean Code",
                2008,
                false,
                7,
                setOf("java", "software-engineering", "best-practices"),
                464,
                "Prentice Hall",
                "Robert C. Martin",
                "978-0132350884",
                "Software Engineering");
        LibraryItem book2 = new Book(
                "ITM-1002",
                "Effective Java",
                2018,
                true,
                9,
                setOf("java", "oop", "programming"),
                416,
                "Addison-Wesley",
                "Joshua Bloch",
                "978-0134685991",
                "Programming");
        LibraryItem book3 = new Book(
                "ITM-1003",
                "Design Patterns",
                1994,
                true,
                6,
                setOf("oop", "architecture", "patterns"),
                395,
                "Addison-Wesley",
                "Erich Gamma",
                "978-0201633610",
                "Software Architecture");
        LibraryItem book4 = new Book(
                "ITM-1004",
                "The Pragmatic Programmer",
                2019,
                true,
                4,
                setOf("software-engineering", "career", "craftsmanship"),
                352,
                "Addison-Wesley",
                "David Thomas",
                "978-0135957059",
                "Software Engineering");

        // Seed Magazines (Hierarchy #1: LibraryItem -> PrintedItem -> Magazine)
        LibraryItem mag1 = new Magazine(
                "ITM-1005",
                "National Geographic",
                2025,
                true,
                3,
                setOf("science", "nature", "geography"),
                128,
                "National Geographic Partners",
                245,
                "October");
        LibraryItem mag2 = new Magazine(
                "ITM-1006",
                "IEEE Software",
                2025,
                false,
                5,
                setOf("software-engineering", "research", "ieee"),
                96,
                "IEEE Computer Society",
                42,
                "November");

        // Seed DVDs (Hierarchy #1: LibraryItem -> MediaItem -> DVD)
        LibraryItem dvd1 = new DVD(
                "ITM-1007",
                "Inception",
                2010,
                true,
                8,
                setOf("sci-fi", "thriller", "cinema"),
                148,
                "Christopher Nolan",
                "PG-13");
        LibraryItem dvd2 = new DVD(
                "ITM-1008",
                "Interstellar",
                2014,
                true,
                5,
                setOf("sci-fi", "space", "drama"),
                169,
                "Christopher Nolan",
                "PG-13");

        for (LibraryItem item : Arrays.asList(book1, book2, book3, book4, mag1, mag2, dvd1, dvd2)) {
            itemRepo.save(item.getId(), item);
        }

        // Seed Members (Hierarchy #2: Person -> Member -> StudentMember / StaffMember)
        Member student1 = new StudentMember(
                "MEM-101",
                "Alice Johnson",
                "alice.johnson@university.edu",
                setOf("LN-5001"),
                "Computer Science");
        Member student2 = new StudentMember(
                "MEM-102",
                "Bob Martinez",
                "bob.martinez@university.edu",
                Collections.emptySet(),
                "Software Engineering");
        Member student3 = new StudentMember(
                "MEM-103",
                "Clara Okafor",
                "clara.okafor@university.edu",
                Collections.emptySet(),
                "Data Science");
        Member staff1 = new StaffMember(
                "MEM-104",
                "Dr. David Chen",
                "david.chen@university.edu",
                setOf("LN-5002"),
                "Computer Science Dept");
        Member staff2 = new StaffMember(
                "MEM-105",
                "Prof. Elena Rostova",
                "elena.rostova@university.edu",
                Collections.emptySet(),
                "Information Systems Dept");

        for (Member member : Arrays.asList(student1, student2, student3, staff1, staff2)) {
            memberRepo.save(member.getId(), member);
        }

        // Seed Loans: 2 active OVERDUE loans (student + staff) + 1 returned loan with collected fine
        LoanRecord overdueStudentLoan = new LoanRecord(
                "LN-5001",
                "ITM-1001",
                "MEM-101",
                today.minusDays(20),
                today.minusDays(6),
                null,
                0.0);
        LoanRecord overdueStaffLoan = new LoanRecord(
                "LN-5002",
                "ITM-1006",
                "MEM-104",
                today.minusDays(15),
                today.minusDays(8),
                null,
                0.0);
        LoanRecord returnedLoan = new LoanRecord(
                "LN-5003",
                "ITM-1007",
                "MEM-102",
                today.minusDays(25),
                today.minusDays(20),
                today.minusDays(16),
                2.00);

        for (LoanRecord loan : Arrays.asList(overdueStudentLoan, overdueStaffLoan, returnedLoan)) {
            loanRepo.save(loan.getLoanId(), loan);
        }
    }

    private static Set<String> setOf(String... values) {
        return new LinkedHashSet<>(Arrays.asList(values));
    }
}
