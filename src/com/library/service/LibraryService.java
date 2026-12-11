package com.library.service;

import com.library.exception.DataPersistenceException;
import com.library.exception.EntityNotFoundException;
import com.library.exception.ItemNotAvailableException;
import com.library.exception.LoanLimitExceededException;
import com.library.model.LibraryItem;
import com.library.model.LoanRecord;
import com.library.model.Member;
import com.library.repository.FilePersistenceService;
import com.library.repository.Repository;
import com.library.strategy.FineCalculationStrategy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Core business service coordinating library operations, polymorphism-driven lending rules,
 * fine calculation strategies, sorting, and Stream API analytics.
 */
public class LibraryService {

    private final Repository<LibraryItem, String> itemRepository;
    private final Repository<Member, String> memberRepository;
    private final Repository<LoanRecord, String> loanRepository;
    private final FineCalculationStrategy defaultFineStrategy;
    private final FilePersistenceService persistenceService;

    public LibraryService(
            Repository<LibraryItem, String> itemRepository,
            Repository<Member, String> memberRepository,
            Repository<LoanRecord, String> loanRepository,
            FineCalculationStrategy defaultFineStrategy,
            FilePersistenceService persistenceService) {
        if (itemRepository == null || memberRepository == null || loanRepository == null) {
            throw new IllegalArgumentException("Repositories must not be null.");
        }
        if (defaultFineStrategy == null) {
            throw new IllegalArgumentException("Default fine strategy must not be null.");
        }
        if (persistenceService == null) {
            throw new IllegalArgumentException("Persistence service must not be null.");
        }
        this.itemRepository = itemRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.defaultFineStrategy = defaultFineStrategy;
        this.persistenceService = persistenceService;
    }

    /**
     * Loads existing CSV records or seeds sample data on first launch.
     *
     * @return true if sample data was seeded, false if loaded from CSV
     */
    public boolean initializeData() {
        return persistenceService.loadOrSeed(itemRepository, memberRepository, loanRepository);
    }

    /**
     * Persists current in-memory state to CSV files.
     */
    public void saveData() throws DataPersistenceException {
        persistenceService.saveAll(itemRepository, memberRepository, loanRepository);
    }

    /**
     * Adds a new catalog item (Book, Magazine, DVD, etc.) to the library repository.
     */
    public LibraryItem addItem(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Library item must not be null.");
        }
        itemRepository.save(item.getId(), item);
        return item;
    }

    /**
     * Registers a new library member (StudentMember or StaffMember).
     */
    public Member registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member must not be null.");
        }
        memberRepository.save(member.getId(), member);
        return member;
    }

    /**
     * Borrows an item for a member, applying polymorphic loan periods and member limits.
     */
    public LoanRecord borrowItem(String itemId, String memberId)
            throws EntityNotFoundException, ItemNotAvailableException, LoanLimitExceededException {
        LibraryItem item = findItemOrThrow(itemId);
        Member member = findMemberOrThrow(memberId);

        if (!member.canBorrowMore()) {
            throw new LoanLimitExceededException(
                    "Member [" + member.getId() + "] " + member.getName()
                            + " has reached the maximum borrow limit ("
                            + member.getMaxBorrowLimit() + ").");
        }

        // Polymorphic check & state update on LibraryItem (Borrowable)
        item.borrowItem();

        LocalDate borrowDate = LocalDate.now();
        // Polymorphic dispatch: Book=14d, Magazine=7d, DVD=5d
        LocalDate dueDate = borrowDate.plusDays(item.getLoanPeriodDays());
        LoanRecord loan = new LoanRecord(item.getId(), member.getId(), borrowDate, dueDate);

        member.addActiveLoan(loan.getLoanId());
        loanRepository.save(loan.getLoanId(), loan);
        itemRepository.save(item.getId(), item);
        memberRepository.save(member.getId(), member);
        return loan;
    }

    /**
     * Returns an item by Loan ID, computing overdue fines via the member's FineCalculationStrategy.
     */
    public LoanRecord returnItem(String loanId) throws EntityNotFoundException {
        String normalizedId = normalizeId(loanId);
        LoanRecord loan = loanRepository.findById(normalizedId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Loan record with ID '" + normalizedId + "' was not found."));

        if (loan.isReturned()) {
            throw new IllegalStateException(
                    "Loan [" + loan.getLoanId() + "] was already returned on " + loan.getReturnDate() + ".");
        }

        LibraryItem item = findItemOrThrow(loan.getItemId());
        Member member = findMemberOrThrow(loan.getMemberId());

        LocalDate returnDate = LocalDate.now();
        long overdueDays = loan.getOverdueDays(returnDate);
        FineCalculationStrategy strategy = resolveFineStrategy(member);
        double fine = strategy.calculateFine(overdueDays);

        loan.markReturned(returnDate, fine);
        item.returnItem();
        member.removeActiveLoan(loan.getLoanId());

        loanRepository.save(loan.getLoanId(), loan);
        itemRepository.save(item.getId(), item);
        memberRepository.save(member.getId(), member);
        return loan;
    }

    public LibraryItem findItemOrThrow(String itemId) throws EntityNotFoundException {
        String normalizedId = normalizeId(itemId);
        return itemRepository.findById(normalizedId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Library item with ID '" + normalizedId + "' was not found."));
    }

    public Member findMemberOrThrow(String memberId) throws EntityNotFoundException {
        String normalizedId = normalizeId(memberId);
        return memberRepository.findById(normalizedId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Member with ID '" + normalizedId + "' was not found."));
    }

    public Optional<LoanRecord> findActiveLoanByItemId(String itemId) {
        String normalizedId = normalizeId(itemId);
        return loanRepository.findAll().stream()
                .filter(loan -> !loan.isReturned())
                .filter(loan -> loan.getItemId().equalsIgnoreCase(normalizedId))
                .findFirst();
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll().stream()
                .sorted(Comparator.comparing(Member::getId))
                .collect(Collectors.toList());
    }

    public List<LoanRecord> getAllLoans() {
        return loanRepository.findAll().stream()
                .sorted(Comparator.comparing(LoanRecord::getBorrowDate).reversed())
                .collect(Collectors.toList());
    }

    public List<LoanRecord> getActiveLoans() {
        return loanRepository.findAll().stream()
                .filter(loan -> !loan.isReturned())
                .sorted(Comparator.comparing(LoanRecord::getDueDate))
                .collect(Collectors.toList());
    }

    public List<LibraryItem> getAvailableItems() {
        return itemRepository.findAll().stream()
                .filter(LibraryItem::isAvailable)
                .sorted()
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // Sorting Methods (Comparable + Comparator)
    // -------------------------------------------------------------------------

    /**
     * Sorts all items using natural ordering defined by {@link LibraryItem#compareTo(LibraryItem)} (by title).
     */
    public List<LibraryItem> getItemsSortedByTitleNatural() {
        List<LibraryItem> items = new ArrayList<>(itemRepository.findAll());
        Collections.sort(items);
        return items;
    }

    /**
     * Sorts all items by title explicitly using a {@link Comparator}.
     */
    public List<LibraryItem> getItemsSortedByTitleComparator() {
        return itemRepository.findAll().stream()
                .sorted(Comparator.comparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(LibraryItem::getId))
                .collect(Collectors.toList());
    }

    /**
     * Sorts all items by publication year (newest first) using a {@link Comparator}.
     */
    public List<LibraryItem> getItemsSortedByYear() {
        return itemRepository.findAll().stream()
                .sorted(Comparator.comparingInt(LibraryItem::getPublicationYear).reversed()
                        .thenComparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * Sorts all items by borrow count (most borrowed first) using a {@link Comparator}.
     */
    public List<LibraryItem> getItemsSortedByBorrowCount() {
        return itemRepository.findAll().stream()
                .sorted(Comparator.comparingInt(LibraryItem::getBorrowCount).reversed()
                        .thenComparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // Stream API Pipelines (5 Required Analytics & Reporting Pipelines)
    // -------------------------------------------------------------------------

    /**
     * Stream Pipeline #1: Search items by title, author/director/publisher, category, or tag.
     * Uses filter -> sorted -> collect with method references.
     */
    public List<LibraryItem> searchItems(String query) {
        return itemRepository.findAll().stream()
                .filter(item -> item.matchesQuery(query))
                .sorted(Comparator.comparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * Stream Pipeline #2: Overdue loans report formatted for console display.
     * Uses filter -> sorted -> map -> collect with lambdas and method references.
     */
    public List<String> getOverdueLoansReport() {
        LocalDate today = LocalDate.now();
        return loanRepository.findAll().stream()
                .filter(loan -> loan.isActiveOverdue(today))
                .sorted(Comparator.comparing(LoanRecord::getDueDate))
                .map(this::formatOverdueLoanReportLine)
                .collect(Collectors.toList());
    }

    /**
     * Stream Pipeline #3a: Total collected fines from returned loans.
     * Uses filter -> mapToDouble -> reduce with method references.
     */
    public double getTotalCollectedFines() {
        return loanRepository.findAll().stream()
                .filter(LoanRecord::isReturned)
                .mapToDouble(LoanRecord::getFineAmount)
                .reduce(0.0, Double::sum);
    }

    /**
     * Stream Pipeline #3b: Total unpaid (currently accrued) fines on active overdue loans.
     * Uses filter -> mapToDouble -> reduce with method references.
     */
    public double getTotalUnpaidFines() {
        LocalDate today = LocalDate.now();
        return loanRepository.findAll().stream()
                .filter(loan -> loan.isActiveOverdue(today))
                .mapToDouble(this::calculateAccruedFine)
                .reduce(0.0, Double::sum);
    }

    /**
     * Stream Pipeline #4: Item counts grouped by polymorphic item category.
     * Uses Collectors.groupingBy with method reference LibraryItem::getCategory.
     */
    public Map<String, Long> getItemCountByCategory() {
        return itemRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        LibraryItem::getCategory,
                        TreeMap::new,
                        Collectors.counting()));
    }

    /**
     * Stream Pipeline #5: Top N most borrowed items.
     * Uses sorted -> limit -> collect with method references.
     */
    public List<LibraryItem> getTopBorrowedItems(int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }
        return itemRepository.findAll().stream()
                .sorted(Comparator.comparingInt(LibraryItem::getBorrowCount).reversed()
                        .thenComparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public double calculateAccruedFine(LoanRecord loan) {
        long overdueDays = loan.getOverdueDays(LocalDate.now());
        FineCalculationStrategy strategy = memberRepository.findById(loan.getMemberId())
                .map(this::resolveFineStrategy)
                .orElse(defaultFineStrategy);
        return strategy.calculateFine(overdueDays);
    }

    private FineCalculationStrategy resolveFineStrategy(Member member) {
        return member.getFineStrategy() != null ? member.getFineStrategy() : defaultFineStrategy;
    }

    private String formatOverdueLoanReportLine(LoanRecord loan) {
        LocalDate today = LocalDate.now();
        long overdueDays = loan.getOverdueDays(today);
        double accruedFine = calculateAccruedFine(loan);

        String itemLabel = itemRepository.findById(loan.getItemId())
                .map(item -> item.getTitle() + " (" + item.getCategory() + ")")
                .orElse(loan.getItemId());
        String memberLabel = memberRepository.findById(loan.getMemberId())
                .map(member -> member.getName() + " [" + member.getMemberType() + "]")
                .orElse(loan.getMemberId());

        return String.format(
                java.util.Locale.US,
                "[%s] Item: %-28s | Member: %-26s | Due: %s | Overdue: %2d days | Est. Fine: $%.2f",
                loan.getLoanId(), itemLabel, memberLabel, loan.getDueDate(), overdueDays, accruedFine);
    }

    private static String normalizeId(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }
}
