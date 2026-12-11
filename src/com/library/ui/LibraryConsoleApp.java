package com.library.ui;

import com.library.exception.DataPersistenceException;
import com.library.exception.EntityNotFoundException;
import com.library.exception.ItemNotAvailableException;
import com.library.exception.LoanLimitExceededException;
import com.library.model.Book;
import com.library.model.DVD;
import com.library.model.LibraryItem;
import com.library.model.LoanRecord;
import com.library.model.Magazine;
import com.library.model.Member;
import com.library.model.StaffMember;
import com.library.model.StudentMember;
import com.library.service.LibraryService;

import java.time.Year;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Interactive console user interface for the Library Management System.
 * Validates all user input safely with try/catch so malformed inputs never crash the application.
 */
public class LibraryConsoleApp {

    private final LibraryService libraryService;
    private final Scanner scanner;
    private boolean running;

    public LibraryConsoleApp(LibraryService libraryService, Scanner scanner) {
        if (libraryService == null || scanner == null) {
            throw new IllegalArgumentException("LibraryService and Scanner must not be null.");
        }
        this.libraryService = libraryService;
        this.scanner = scanner;
        this.running = true;
    }

    public void start() {
        boolean seeded = libraryService.initializeData();
        printBanner(seeded);

        while (running) {
            printMainMenu();
            Integer choice = readMenuChoice("Select an option (1-9): ", 1, 9);
            if (choice == null) {
                System.out.println("\nInput stream closed. Saving data and exiting...");
                saveAndExit();
                break;
            }

            switch (choice) {
                case 1:
                    handleViewAndSortItems();
                    break;
                case 2:
                    handleSearchItems();
                    break;
                case 3:
                    handleAddItem();
                    break;
                case 4:
                    handleMemberMenu();
                    break;
                case 5:
                    handleBorrowItem();
                    break;
                case 6:
                    handleReturnItem();
                    break;
                case 7:
                    handleOverdueReport();
                    break;
                case 8:
                    handleStatistics();
                    break;
                case 9:
                    saveAndExit();
                    break;
                default:
                    System.out.println("Invalid option. Please choose between 1 and 9.");
            }
        }
    }

    private void printBanner(boolean seeded) {
        System.out.println("=========================================================================");
        System.out.println("               UNIVERSITY LIBRARY MANAGEMENT SYSTEM (SFT6207)            ");
        System.out.println("=========================================================================");
        if (seeded) {
            System.out.println("[Info] First run detected: seeded sample catalog, members, and overdue loans.");
        } else {
            System.out.println("[Info] Loaded existing library data from CSV persistence files.");
        }
    }

    private void printMainMenu() {
        System.out.println("\n----------------------------- MAIN MENU ---------------------------------");
        System.out.println("  1. View & Sort Library Items");
        System.out.println("  2. Search Items (Title / Author / Director / Publisher / Tag)");
        System.out.println("  3. Add New Library Item (Book / Magazine / DVD)");
        System.out.println("  4. View & Register Members (Student / Staff)");
        System.out.println("  5. Borrow an Item");
        System.out.println("  6. Return an Item");
        System.out.println("  7. Overdue Loans Report");
        System.out.println("  8. Library Statistics & Analytics");
        System.out.println("  9. Save & Exit");
        System.out.println("-------------------------------------------------------------------------");
    }

    private void handleViewAndSortItems() {
        System.out.println("\n--- View & Sort Library Items ---");
        System.out.println("  1. Sort by Title (Natural Order - Comparable)");
        System.out.println("  2. Sort by Publication Year (Newest First - Comparator)");
        System.out.println("  3. Sort by Borrow Count (Most Popular First - Comparator)");
        System.out.println("  4. Back to Main Menu");

        Integer option = readMenuChoice("Choose sort order (1-4): ", 1, 4);
        if (option == null || option == 4) {
            return;
        }

        List<LibraryItem> items;
        String header;
        switch (option) {
            case 1:
                items = libraryService.getItemsSortedByTitleNatural();
                header = "CATALOG SORTED BY TITLE (Comparable)";
                break;
            case 2:
                items = libraryService.getItemsSortedByYear();
                header = "CATALOG SORTED BY PUBLICATION YEAR (Comparator)";
                break;
            case 3:
                items = libraryService.getItemsSortedByBorrowCount();
                header = "CATALOG SORTED BY BORROW COUNT (Comparator)";
                break;
            default:
                return;
        }

        printItemsList(header, items);
    }

    private void handleSearchItems() {
        System.out.println("\n--- Search Library Catalog ---");
        String query = readNonEmptyString("Enter keyword (title, author, director, publisher, or tag): ");
        if (query == null) {
            return;
        }
        List<LibraryItem> results = libraryService.searchItems(query);
        printItemsList("SEARCH RESULTS FOR '" + query + "'", results);
    }

    private void handleAddItem() {
        System.out.println("\n--- Add New Library Item ---");
        System.out.println("  1. Book");
        System.out.println("  2. Magazine");
        System.out.println("  3. DVD");
        System.out.println("  4. Cancel");

        Integer type = readMenuChoice("Select item category (1-4): ", 1, 4);
        if (type == null || type == 4) {
            return;
        }

        String title = readNonEmptyString("Title: ");
        if (title == null) {
            return;
        }
        int maxYear = Year.now().getValue() + 1;
        Integer year = readIntInRange("Publication Year (1000-" + maxYear + "): ", 1000, maxYear);
        if (year == null) {
            return;
        }
        Set<String> tags = readTags("Tags (comma-separated, optional): ");
        if (tags == null) {
            return;
        }

        try {
            LibraryItem newItem;
            switch (type) {
                case 1:
                    newItem = promptAndCreateBook(title, year, tags);
                    break;
                case 2:
                    newItem = promptAndCreateMagazine(title, year, tags);
                    break;
                case 3:
                    newItem = promptAndCreateDvd(title, year, tags);
                    break;
                default:
                    return;
            }
            if (newItem != null) {
                libraryService.addItem(newItem);
                System.out.println("[Success] Added new " + newItem.getCategory() + ": " + newItem);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("[Error] Could not add item: " + e.getMessage());
        }
    }

    private Book promptAndCreateBook(String title, int year, Set<String> tags) {
        String author = readNonEmptyString("Author: ");
        if (author == null) {
            return null;
        }
        String isbn = readNonEmptyString("ISBN: ");
        if (isbn == null) {
            return null;
        }
        String genre = readNonEmptyString("Genre: ");
        if (genre == null) {
            return null;
        }
        Integer pages = readIntInRange("Page count: ", 1, 50000);
        if (pages == null) {
            return null;
        }
        String publisher = readNonEmptyString("Publisher: ");
        if (publisher == null) {
            return null;
        }
        return new Book(title, year, tags, pages, publisher, author, isbn, genre);
    }

    private Magazine promptAndCreateMagazine(String title, int year, Set<String> tags) {
        Integer issueNumber = readIntInRange("Issue number: ", 1, 100000);
        if (issueNumber == null) {
            return null;
        }
        String month = readNonEmptyString("Publication month (e.g., March): ");
        if (month == null) {
            return null;
        }
        Integer pages = readIntInRange("Page count: ", 1, 5000);
        if (pages == null) {
            return null;
        }
        String publisher = readNonEmptyString("Publisher: ");
        if (publisher == null) {
            return null;
        }
        return new Magazine(title, year, tags, pages, publisher, issueNumber, month);
    }

    private DVD promptAndCreateDvd(String title, int year, Set<String> tags) {
        String director = readNonEmptyString("Director: ");
        if (director == null) {
            return null;
        }
        String rating = readNonEmptyString("Rating (e.g., G, PG, PG-13, R): ");
        if (rating == null) {
            return null;
        }
        Integer duration = readIntInRange("Duration (minutes): ", 1, 1000);
        if (duration == null) {
            return null;
        }
        return new DVD(title, year, tags, duration, director, rating);
    }

    private void handleMemberMenu() {
        System.out.println("\n--- Member Management ---");
        System.out.println("  1. View All Registered Members");
        System.out.println("  2. Register New Student Member (Max 5 loans, $0.50/day fine)");
        System.out.println("  3. Register New Staff Member (Max 10 loans, $0.25/day fine, 3-day grace)");
        System.out.println("  4. Back to Main Menu");

        Integer option = readMenuChoice("Choose an option (1-4): ", 1, 4);
        if (option == null || option == 4) {
            return;
        }

        switch (option) {
            case 1:
                printMembersList();
                break;
            case 2:
                registerMemberFlow(true);
                break;
            case 3:
                registerMemberFlow(false);
                break;
            default:
                break;
        }
    }

    private void printMembersList() {
        List<Member> members = libraryService.getAllMembers();
        System.out.println("\n=== REGISTERED MEMBERS (" + members.size() + ") ===");
        if (members.isEmpty()) {
            System.out.println("No registered members.");
            return;
        }
        for (Member member : members) {
            System.out.println("  " + member);
        }
    }

    private void registerMemberFlow(boolean isStudent) {
        System.out.println("\n--- Register New " + (isStudent ? "Student" : "Staff") + " Member ---");
        String name = readNonEmptyString("Full Name: ");
        if (name == null) {
            return;
        }
        String email = readValidEmail("Email Address: ");
        if (email == null) {
            return;
        }
        String extraPrompt = isStudent ? "Major / Program: " : "Department: ";
        String extra = readNonEmptyString(extraPrompt);
        if (extra == null) {
            return;
        }

        try {
            Member member = isStudent
                    ? new StudentMember(name, email, extra)
                    : new StaffMember(name, email, extra);
            libraryService.registerMember(member);
            System.out.println("[Success] Registered member: " + member);
        } catch (IllegalArgumentException e) {
            System.out.println("[Error] Could not register member: " + e.getMessage());
        }
    }

    private void handleBorrowItem() {
        System.out.println("\n--- Borrow a Library Item ---");
        List<LibraryItem> available = libraryService.getAvailableItems();
        if (available.isEmpty()) {
            System.out.println("No items are currently available to borrow.");
            return;
        }
        printItemsList("AVAILABLE ITEMS", available);
        printMembersList();

        String itemId = readNonEmptyString("\nEnter Item ID to borrow (e.g., ITM-1002): ");
        if (itemId == null) {
            return;
        }
        String memberId = readNonEmptyString("Enter Member ID (e.g., MEM-101): ");
        if (memberId == null) {
            return;
        }

        try {
            LoanRecord loan = libraryService.borrowItem(itemId, memberId);
            System.out.println("[Success] Item borrowed successfully!");
            System.out.println("  " + loan);
        } catch (EntityNotFoundException | ItemNotAvailableException | LoanLimitExceededException e) {
            System.out.println("[Error] Borrow failed: " + e.getMessage());
        }
    }

    private void handleReturnItem() {
        System.out.println("\n--- Return a Borrowed Item ---");
        List<LoanRecord> activeLoans = libraryService.getActiveLoans();
        if (activeLoans.isEmpty()) {
            System.out.println("There are no active loans to return.");
            return;
        }

        System.out.println("=== ACTIVE LOANS (" + activeLoans.size() + ") ===");
        for (LoanRecord loan : activeLoans) {
            double estFine = libraryService.calculateAccruedFine(loan);
            System.out.printf(java.util.Locale.US, "  %s | Accrued Fine: $%.2f%n", loan, estFine);
        }

        String inputId = readNonEmptyString("\nEnter Loan ID (e.g., LN-5001) or Item ID (e.g., ITM-1001): ");
        if (inputId == null) {
            return;
        }

        String loanIdToReturn = inputId.trim().toUpperCase();
        if (loanIdToReturn.startsWith("ITM-")) {
            Optional<LoanRecord> activeByItem = libraryService.findActiveLoanByItemId(loanIdToReturn);
            if (!activeByItem.isPresent()) {
                System.out.println("[Error] No active loan found for item ID '" + loanIdToReturn + "'.");
                return;
            }
            loanIdToReturn = activeByItem.get().getLoanId();
        }

        try {
            LoanRecord returned = libraryService.returnItem(loanIdToReturn);
            System.out.println("[Success] Item returned!");
            System.out.println("  " + returned);
            if (returned.getFineAmount() > 0.0) {
                System.out.printf(java.util.Locale.US, "  [Notice] Overdue fine assessed: $%.2f%n", returned.getFineAmount());
            } else {
                System.out.println("  [Notice] Returned with $0.00 fine.");
            }
        } catch (EntityNotFoundException | IllegalStateException e) {
            System.out.println("[Error] Return failed: " + e.getMessage());
        }
    }

    private void handleOverdueReport() {
        System.out.println("\n=== OVERDUE LOANS REPORT ===");
        List<String> reportLines = libraryService.getOverdueLoansReport();
        if (reportLines.isEmpty()) {
            System.out.println("No active overdue loans. All borrowers are in good standing!");
            return;
        }
        for (String line : reportLines) {
            System.out.println("  " + line);
        }
        System.out.printf("Total Active Overdue Loans : %d%n", reportLines.size());
        System.out.printf(java.util.Locale.US, "Total Unpaid Accrued Fines : $%.2f%n", libraryService.getTotalUnpaidFines());
    }

    private void handleStatistics() {
        System.out.println("\n=== LIBRARY STATISTICS & ANALYTICS (Stream API) ===");

        List<LibraryItem> allItems = libraryService.getItemsSortedByTitleNatural();
        long availableCount = libraryService.getAvailableItems().size();
        long borrowedCount = allItems.size() - availableCount;

        System.out.printf("Total Catalog Items        : %d (Available: %d | Borrowed: %d)%n",
                allItems.size(), availableCount, borrowedCount);
        System.out.printf("Total Registered Members   : %d%n", libraryService.getAllMembers().size());
        System.out.printf("Active Loans               : %d%n", libraryService.getActiveLoans().size());
        System.out.printf(java.util.Locale.US, "Total Collected Fines      : $%.2f%n", libraryService.getTotalCollectedFines());
        System.out.printf(java.util.Locale.US, "Total Unpaid Accrued Fines : $%.2f%n", libraryService.getTotalUnpaidFines());

        System.out.println("\n-- Items Grouped by Category (Collectors.groupingBy) --");
        Map<String, Long> byCategory = libraryService.getItemCountByCategory();
        byCategory.forEach((category, count) ->
                System.out.printf("  %-12s : %d%n", category, count));

        System.out.println("\n-- Top 3 Most Borrowed Items (sorted + limit) --");
        List<LibraryItem> topItems = libraryService.getTopBorrowedItems(3);
        int rank = 1;
        for (LibraryItem item : topItems) {
            System.out.printf("  #%d [%s] %-28s (%s) - %d borrows%n",
                    rank++, item.getId(), item.getTitle(), item.getCategory(), item.getBorrowCount());
        }
    }

    private void saveAndExit() {
        try {
            libraryService.saveData();
            System.out.println("[Success] All library data saved to CSV files in 'data/'. Goodbye!");
        } catch (DataPersistenceException e) {
            System.err.println("[Error] Failed to save data: " + e.getMessage());
        }
        running = false;
    }

    private void printItemsList(String header, List<LibraryItem> items) {
        System.out.println("\n=== " + header + " (" + items.size() + ") ===");
        if (items.isEmpty()) {
            System.out.println("  No matching items found.");
            return;
        }
        for (LibraryItem item : items) {
            System.out.println("  " + item);
        }
    }

    // -------------------------------------------------------------------------
    // Safe Console Input Helpers (Never crash on invalid input or EOF)
    // -------------------------------------------------------------------------

    private Integer readMenuChoice(String prompt, int min, int max) {
        return readIntInRange(prompt, min, max);
    }

    private Integer readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String raw = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(raw);
                if (value < min || value > max) {
                    System.out.printf("[Invalid Input] Please enter a number between %d and %d.%n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("[Invalid Input] '" + raw + "' is not a valid integer. Please try again.");
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) {
                System.out.println("[Invalid Input] Value cannot be empty. Please try again.");
                continue;
            }
            return raw;
        }
    }

    private String readValidEmail(String prompt) {
        while (true) {
            String raw = readNonEmptyString(prompt);
            if (raw == null) {
                return null;
            }
            if (!raw.contains("@") || raw.startsWith("@") || raw.endsWith("@")) {
                System.out.println("[Invalid Input] Please enter a valid email address (e.g., user@university.edu).");
                continue;
            }
            return raw;
        }
    }

    private Set<String> readTags(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) {
            return Collections.emptySet();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
