# PROJECT_SUMMARY.md — SFT6207 Library Management System (Topic A1)

Complete architectural specification for UML class diagrams and presentation slides.

**Visibility Legend:** `+` public | `-` private | `#` protected | `~` package-private

---

## 1. Complete Package, Interface, and Class Inventory

*(Total: 6 packages, 3 interfaces, 5 abstract classes, 18 concrete classes, 0 enums — polymorphic hierarchies and Strategy objects are used throughout instead of enum-based conditional branching.)*

---

### Package 1: `com.library.model`

#### Interface `Borrowable`
- **Methods:**
  - `+ borrowItem() : void` *(throws `ItemNotAvailableException`)*
  - `+ returnItem() : void`
  - `+ isAvailable() : boolean`

#### Abstract Class `LibraryItem` *(implements `Borrowable`, `Comparable<LibraryItem>`)*
- **Fields:**
  - `- static idCounter : int`
  - `- final id : String`
  - `- title : String`
  - `- publicationYear : int`
  - `- available : boolean`
  - `- borrowCount : int`
  - `- final tags : Set<String>`
- **Constructors:**
  - `# LibraryItem(String title, int publicationYear, Set<String> tags)`
  - `# LibraryItem(String id, String title, int publicationYear, boolean available, int borrowCount, Set<String> tags)`
- **Methods:**
  - `- static generateNextId() : String`
  - `+ static syncIdCounter(String existingId) : void`
  - `- static validateTitle(String title) : void`
  - `- static validatePublicationYear(int publicationYear) : void`
  - `+ abstract getLoanPeriodDays() : int`
  - `+ abstract getCategory() : String`
  - `+ abstract getDetails() : String`
  - `+ abstract toCsvRow() : String`
  - `+ borrowItem() : void` *(throws `ItemNotAvailableException`)*
  - `+ returnItem() : void`
  - `+ isAvailable() : boolean`
  - `+ matchesQuery(String query) : boolean`
  - `+ compareTo(LibraryItem other) : int`
  - `+ getId() : String`
  - `+ getTitle() : String`
  - `+ setTitle(String title) : void`
  - `+ getPublicationYear() : int`
  - `+ setPublicationYear(int publicationYear) : void`
  - `+ getBorrowCount() : int`
  - `+ getTags() : Set<String>`
  - `+ addTag(String tag) : void`
  - `+ removeTag(String tag) : boolean`
  - `# formatTagsForCsv() : String`
  - `# static escapeCsv(String value) : String`
  - `+ equals(Object obj) : boolean`
  - `+ hashCode() : int`
  - `+ toString() : String`

#### Abstract Class `PrintedItem` *(extends `LibraryItem`)*
- **Fields:**
  - `- pages : int`
  - `- publisher : String`
- **Constructors:**
  - `# PrintedItem(String title, int publicationYear, Set<String> tags, int pages, String publisher)`
  - `# PrintedItem(String id, String title, int publicationYear, boolean available, int borrowCount, Set<String> tags, int pages, String publisher)`
- **Methods:**
  - `+ getPages() : int`
  - `+ final setPages(int pages) : void`
  - `+ getPublisher() : String`
  - `+ final setPublisher(String publisher) : void`
  - `+ matchesQuery(String query) : boolean`

#### Class `Book` *(extends `PrintedItem`)*
- **Fields:**
  - `- static final LOAN_PERIOD_DAYS : int` *(= 14)*
  - `- author : String`
  - `- isbn : String`
  - `- genre : String`
- **Constructors:**
  - `+ Book(String title, int publicationYear, Set<String> tags, int pages, String publisher, String author, String isbn, String genre)`
  - `+ Book(String id, String title, int publicationYear, boolean available, int borrowCount, Set<String> tags, int pages, String publisher, String author, String isbn, String genre)`
- **Methods:**
  - `+ getAuthor() : String`
  - `+ final setAuthor(String author) : void`
  - `+ getIsbn() : String`
  - `+ final setIsbn(String isbn) : void`
  - `+ getGenre() : String`
  - `+ final setGenre(String genre) : void`
  - `+ getLoanPeriodDays() : int`
  - `+ getCategory() : String`
  - `+ getDetails() : String`
  - `+ matchesQuery(String query) : boolean`
  - `+ toCsvRow() : String`

#### Class `Magazine` *(extends `PrintedItem`)*
- **Fields:**
  - `- static final LOAN_PERIOD_DAYS : int` *(= 7)*
  - `- issueNumber : int`
  - `- month : String`
- **Constructors:**
  - `+ Magazine(String title, int publicationYear, Set<String> tags, int pages, String publisher, int issueNumber, String month)`
  - `+ Magazine(String id, String title, int publicationYear, boolean available, int borrowCount, Set<String> tags, int pages, String publisher, int issueNumber, String month)`
- **Methods:**
  - `+ getIssueNumber() : int`
  - `+ final setIssueNumber(int issueNumber) : void`
  - `+ getMonth() : String`
  - `+ final setMonth(String month) : void`
  - `+ getLoanPeriodDays() : int`
  - `+ getCategory() : String`
  - `+ getDetails() : String`
  - `+ matchesQuery(String query) : boolean`
  - `+ toCsvRow() : String`

#### Abstract Class `MediaItem` *(extends `LibraryItem`)*
- **Fields:**
  - `- durationMinutes : int`
- **Constructors:**
  - `# MediaItem(String title, int publicationYear, Set<String> tags, int durationMinutes)`
  - `# MediaItem(String id, String title, int publicationYear, boolean available, int borrowCount, Set<String> tags, int durationMinutes)`
- **Methods:**
  - `+ getDurationMinutes() : int`
  - `+ final setDurationMinutes(int durationMinutes) : void`

#### Class `DVD` *(extends `MediaItem`)*
- **Fields:**
  - `- static final LOAN_PERIOD_DAYS : int` *(= 5)*
  - `- director : String`
  - `- rating : String`
- **Constructors:**
  - `+ DVD(String title, int publicationYear, Set<String> tags, int durationMinutes, String director, String rating)`
  - `+ DVD(String id, String title, int publicationYear, boolean available, int borrowCount, Set<String> tags, int durationMinutes, String director, String rating)`
- **Methods:**
  - `+ getDirector() : String`
  - `+ final setDirector(String director) : void`
  - `+ getRating() : String`
  - `+ final setRating(String rating) : void`
  - `+ getLoanPeriodDays() : int`
  - `+ getCategory() : String`
  - `+ getDetails() : String`
  - `+ matchesQuery(String query) : boolean`
  - `+ toCsvRow() : String`

#### Abstract Class `Person`
- **Fields:**
  - `- final id : String`
  - `- name : String`
  - `- email : String`
- **Constructors:**
  - `# Person(String id, String name, String email)`
- **Methods:**
  - `+ getId() : String`
  - `+ getName() : String`
  - `+ final setName(String name) : void`
  - `+ getEmail() : String`
  - `+ final setEmail(String email) : void`
  - `# static escapeCsv(String value) : String`
  - `+ equals(Object obj) : boolean`
  - `+ hashCode() : int`
  - `+ toString() : String`

#### Abstract Class `Member` *(extends `Person`)*
- **Fields:**
  - `- static idCounter : int`
  - `- maxBorrowLimit : int`
  - `- final activeLoanIds : Set<String>`
- **Constructors:**
  - `# Member(String name, String email, int maxBorrowLimit)`
  - `# Member(String id, String name, String email, int maxBorrowLimit, Set<String> activeLoanIds)`
- **Methods:**
  - `- static generateNextId() : String`
  - `+ static syncIdCounter(String existingId) : void`
  - `+ abstract getMemberType() : String`
  - `+ abstract getFineStrategy() : FineCalculationStrategy`
  - `+ abstract getDetails() : String`
  - `+ abstract toCsvRow() : String`
  - `+ getMaxBorrowLimit() : int`
  - `# setMaxBorrowLimit(int maxBorrowLimit) : void`
  - `+ getActiveLoanIds() : Set<String>`
  - `+ getActiveLoanCount() : int`
  - `+ canBorrowMore() : boolean`
  - `+ addActiveLoan(String loanId) : void` *(throws `LoanLimitExceededException`)*
  - `+ removeActiveLoan(String loanId) : void`
  - `# formatActiveLoansForCsv() : String`
  - `+ toString() : String`

#### Class `StudentMember` *(extends `Member`)*
- **Fields:**
  - `+ static final STUDENT_BORROW_LIMIT : int` *(= 5)*
  - `- major : String`
  - `- final fineStrategy : FineCalculationStrategy`
- **Constructors:**
  - `+ StudentMember(String name, String email, String major)`
  - `+ StudentMember(String id, String name, String email, Set<String> activeLoanIds, String major)`
- **Methods:**
  - `+ getMajor() : String`
  - `+ final setMajor(String major) : void`
  - `+ getMemberType() : String`
  - `+ getFineStrategy() : FineCalculationStrategy`
  - `+ getDetails() : String`
  - `+ toCsvRow() : String`

#### Class `StaffMember` *(extends `Member`)*
- **Fields:**
  - `+ static final STAFF_BORROW_LIMIT : int` *(= 10)*
  - `- department : String`
  - `- final fineStrategy : FineCalculationStrategy`
- **Constructors:**
  - `+ StaffMember(String name, String email, String department)`
  - `+ StaffMember(String id, String name, String email, Set<String> activeLoanIds, String department)`
- **Methods:**
  - `+ getDepartment() : String`
  - `+ final setDepartment(String department) : void`
  - `+ getMemberType() : String`
  - `+ getFineStrategy() : FineCalculationStrategy`
  - `+ getDetails() : String`
  - `+ toCsvRow() : String`

#### Class `LoanRecord`
- **Fields:**
  - `- static idCounter : int`
  - `- final loanId : String`
  - `- final itemId : String`
  - `- final memberId : String`
  - `- final borrowDate : LocalDate`
  - `- final dueDate : LocalDate`
  - `- returnDate : LocalDate`
  - `- fineAmount : double`
- **Constructors:**
  - `+ LoanRecord(String itemId, String memberId, LocalDate borrowDate, LocalDate dueDate)`
  - `+ LoanRecord(String loanId, String itemId, String memberId, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate, double fineAmount)`
- **Methods:**
  - `- static generateNextId() : String`
  - `+ static syncIdCounter(String existingId) : void`
  - `+ getLoanId() : String`
  - `+ getItemId() : String`
  - `+ getMemberId() : String`
  - `+ getBorrowDate() : LocalDate`
  - `+ getDueDate() : LocalDate`
  - `+ getReturnDate() : LocalDate`
  - `+ getFineAmount() : double`
  - `+ isReturned() : boolean`
  - `+ isActiveOverdue(LocalDate referenceDate) : boolean`
  - `+ getOverdueDays(LocalDate referenceDate) : long`
  - `+ markReturned(LocalDate returnDate, double fineAmount) : void`
  - `+ toCsvRow() : String`
  - `+ equals(Object obj) : boolean`
  - `+ hashCode() : int`
  - `+ toString() : String`

---

### Package 2: `com.library.strategy`

#### Interface `FineCalculationStrategy`
- **Methods:**
  - `+ calculateFine(long overdueDays) : double`
  - `+ getStrategyName() : String`

#### Class `StandardFineStrategy` *(implements `FineCalculationStrategy`)*
- **Fields:**
  - `- static final DAILY_RATE : double` *(= 1.00)*
- **Methods:**
  - `+ calculateFine(long overdueDays) : double`
  - `+ getStrategyName() : String`

#### Class `StudentDiscountFineStrategy` *(implements `FineCalculationStrategy`)*
- **Fields:**
  - `- static final DAILY_RATE : double` *(= 0.50)*
- **Methods:**
  - `+ calculateFine(long overdueDays) : double`
  - `+ getStrategyName() : String`

#### Class `StaffFineStrategy` *(implements `FineCalculationStrategy`)*
- **Fields:**
  - `- static final DAILY_RATE : double` *(= 0.25)*
  - `- static final GRACE_PERIOD_DAYS : long` *(= 3L)*
- **Methods:**
  - `+ calculateFine(long overdueDays) : double`
  - `+ getStrategyName() : String`

---

### Package 3: `com.library.exception`

#### Class `ItemNotAvailableException` *(extends `Exception`)*
- **Fields:**
  - `- static final serialVersionUID : long`
- **Constructors:**
  - `+ ItemNotAvailableException(String message)`
  - `+ ItemNotAvailableException(String message, Throwable cause)`

#### Class `EntityNotFoundException` *(extends `Exception`)*
- **Fields:**
  - `- static final serialVersionUID : long`
- **Constructors:**
  - `+ EntityNotFoundException(String message)`
  - `+ EntityNotFoundException(String message, Throwable cause)`

#### Class `LoanLimitExceededException` *(extends `Exception`)*
- **Fields:**
  - `- static final serialVersionUID : long`
- **Constructors:**
  - `+ LoanLimitExceededException(String message)`
  - `+ LoanLimitExceededException(String message, Throwable cause)`

#### Class `DataPersistenceException` *(extends `Exception`)*
- **Fields:**
  - `- static final serialVersionUID : long`
- **Constructors:**
  - `+ DataPersistenceException(String message)`
  - `+ DataPersistenceException(String message, Throwable cause)`

---

### Package 4: `com.library.repository`

#### Interface `Repository<T, ID>`
- **Methods:**
  - `+ save(ID id, T entity) : void`
  - `+ findById(ID id) : Optional<T>`
  - `+ findAll() : List<T>`
  - `+ deleteById(ID id) : boolean`
  - `+ existsById(ID id) : boolean`

#### Class `InMemoryRepository<T, ID>` *(implements `Repository<T, ID>`)*
- **Fields:**
  - `- final storage : Map<ID, T>`
- **Methods:**
  - `+ save(ID id, T entity) : void`
  - `+ findById(ID id) : Optional<T>`
  - `+ findAll() : List<T>`
  - `+ deleteById(ID id) : boolean`
  - `+ existsById(ID id) : boolean`

#### Class `FilePersistenceService`
- **Fields:**
  - `- static final ITEMS_HEADER : String`
  - `- static final MEMBERS_HEADER : String`
  - `- static final LOANS_HEADER : String`
  - `- final dataDirectory : Path`
  - `- final itemsFile : Path`
  - `- final membersFile : Path`
  - `- final loansFile : Path`
- **Constructors:**
  - `+ FilePersistenceService(Path dataDirectory)`
- **Methods:**
  - `+ getDataDirectory() : Path`
  - `+ loadOrSeed(Repository<LibraryItem, String> itemRepo, Repository<Member, String> memberRepo, Repository<LoanRecord, String> loanRepo) : boolean`
  - `+ saveAll(Repository<LibraryItem, String> itemRepo, Repository<Member, String> memberRepo, Repository<LoanRecord, String> loanRepo) : void` *(throws `DataPersistenceException`)*
  - `- saveItems(Repository<LibraryItem, String> itemRepo) : void`
  - `- saveMembers(Repository<Member, String> memberRepo) : void`
  - `- saveLoans(Repository<LoanRecord, String> loanRepo) : void`
  - `- loadItems(Repository<LibraryItem, String> itemRepo) : void`
  - `- loadMembers(Repository<Member, String> memberRepo) : void`
  - `- loadLoans(Repository<LoanRecord, String> loanRepo) : void`
  - `- parseItemRow(List<String> cols) : LibraryItem`
  - `- parseMemberRow(List<String> cols) : Member`
  - `- parseLoanRow(List<String> cols) : LoanRecord`
  - `- parseSemicolonSet(String raw) : Set<String>`
  - `~ static parseCsvLine(String line) : List<String>`
  - `- seedSampleData(Repository<LibraryItem, String> itemRepo, Repository<Member, String> memberRepo, Repository<LoanRecord, String> loanRepo) : void`
  - `- static setOf(String... values) : Set<String>`

---

### Package 5: `com.library.service`

#### Class `LibraryService`
- **Fields:**
  - `- final itemRepository : Repository<LibraryItem, String>`
  - `- final memberRepository : Repository<Member, String>`
  - `- final loanRepository : Repository<LoanRecord, String>`
  - `- final defaultFineStrategy : FineCalculationStrategy`
  - `- final persistenceService : FilePersistenceService`
- **Constructors:**
  - `+ LibraryService(Repository<LibraryItem, String> itemRepository, Repository<Member, String> memberRepository, Repository<LoanRecord, String> loanRepository, FineCalculationStrategy defaultFineStrategy, FilePersistenceService persistenceService)`
- **Methods:**
  - `+ initializeData() : boolean`
  - `+ saveData() : void` *(throws `DataPersistenceException`)*
  - `+ addItem(LibraryItem item) : LibraryItem`
  - `+ registerMember(Member member) : Member`
  - `+ borrowItem(String itemId, String memberId) : LoanRecord` *(throws `EntityNotFoundException`, `ItemNotAvailableException`, `LoanLimitExceededException`)*
  - `+ returnItem(String loanId) : LoanRecord` *(throws `EntityNotFoundException`)*
  - `+ findItemOrThrow(String itemId) : LibraryItem` *(throws `EntityNotFoundException`)*
  - `+ findMemberOrThrow(String memberId) : Member` *(throws `EntityNotFoundException`)*
  - `+ findActiveLoanByItemId(String itemId) : Optional<LoanRecord>`
  - `+ getAllMembers() : List<Member>`
  - `+ getAllLoans() : List<LoanRecord>`
  - `+ getActiveLoans() : List<LoanRecord>`
  - `+ getAvailableItems() : List<LibraryItem>`
  - `+ getItemsSortedByTitleNatural() : List<LibraryItem>`
  - `+ getItemsSortedByTitleComparator() : List<LibraryItem>`
  - `+ getItemsSortedByYear() : List<LibraryItem>`
  - `+ getItemsSortedByBorrowCount() : List<LibraryItem>`
  - `+ searchItems(String query) : List<LibraryItem>` *(Stream #1)*
  - `+ getOverdueLoansReport() : List<String>` *(Stream #2)*
  - `+ getTotalCollectedFines() : double` *(Stream #3a)*
  - `+ getTotalUnpaidFines() : double` *(Stream #3b)*
  - `+ getItemCountByCategory() : Map<String, Long>` *(Stream #4)*
  - `+ getTopBorrowedItems(int limit) : List<LibraryItem>` *(Stream #5)*
  - `+ calculateAccruedFine(LoanRecord loan) : double`
  - `- resolveFineStrategy(Member member) : FineCalculationStrategy`
  - `- formatOverdueLoanReportLine(LoanRecord loan) : String`
  - `- static normalizeId(String id) : String`

---

### Package 6: `com.library.ui`

#### Class `LibraryConsoleApp`
- **Fields:**
  - `- final libraryService : LibraryService`
  - `- final scanner : Scanner`
  - `- running : boolean`
- **Constructors:**
  - `+ LibraryConsoleApp(LibraryService libraryService, Scanner scanner)`
- **Methods:**
  - `+ start() : void`
  - `- printBanner(boolean seeded) : void`
  - `- printMainMenu() : void`
  - `- handleViewAndSortItems() : void`
  - `- handleSearchItems() : void`
  - `- handleAddItem() : void`
  - `- promptAndCreateBook(String title, int year, Set<String> tags) : Book`
  - `- promptAndCreateMagazine(String title, int year, Set<String> tags) : Magazine`
  - `- promptAndCreateDvd(String title, int year, Set<String> tags) : DVD`
  - `- handleMemberMenu() : void`
  - `- printMembersList() : void`
  - `- registerMemberFlow(boolean isStudent) : void`
  - `- handleBorrowItem() : void`
  - `- handleReturnItem() : void`
  - `- handleOverdueReport() : void`
  - `- handleStatistics() : void`
  - `- saveAndExit() : void`
  - `- printItemsList(String header, List<LibraryItem> items) : void`
  - `- readMenuChoice(String prompt, int min, int max) : Integer`
  - `- readIntInRange(String prompt, int min, int max) : Integer`
  - `- readNonEmptyString(String prompt) : String`
  - `- readValidEmail(String prompt) : String`
  - `- readTags(String prompt) : Set<String>`

#### Class `Main`
- **Methods:**
  - `+ static main(String[] args) : void`

---

## 2. UML Relationships

### Inheritance (`extends` — Generalization)
- `PrintedItem` --|> `LibraryItem`
- `Book` --|> `PrintedItem`
- `Magazine` --|> `PrintedItem`
- `MediaItem` --|> `LibraryItem`
- `DVD` --|> `MediaItem`
- `Member` --|> `Person`
- `StudentMember` --|> `Member`
- `StaffMember` --|> `Member`
- `ItemNotAvailableException` --|> `java.lang.Exception`
- `EntityNotFoundException` --|> `java.lang.Exception`
- `LoanLimitExceededException` --|> `java.lang.Exception`
- `DataPersistenceException` --|> `java.lang.Exception`

### Interface Implementation (`implements` — Realization)
- `LibraryItem` ..|> `Borrowable`
- `LibraryItem` ..|> `java.lang.Comparable<LibraryItem>`
- `StandardFineStrategy` ..|> `FineCalculationStrategy`
- `StudentDiscountFineStrategy` ..|> `FineCalculationStrategy`
- `StaffFineStrategy` ..|> `FineCalculationStrategy`
- `InMemoryRepository<T, ID>` ..|> `Repository<T, ID>`

### Composition (`*--` — Lifecycle-Bound Ownership)
- `StudentMember` `*--` `StudentDiscountFineStrategy` *(1..1, created inside `StudentMember`)*
- `StaffMember` `*--` `StaffFineStrategy` *(1..1, created inside `StaffMember`)*
- `LibraryItem` `*--` `Set<String>` *(tags collection owned by item)*
- `Member` `*--` `Set<String>` *(activeLoanIds collection owned by member)*
- `InMemoryRepository<T, ID>` `*--` `Map<ID, T>` *(internal storage map owned by repository)*

### Aggregation (`o--` — Shared / Injected Collaborators)
- `LibraryService` `o--` `Repository<LibraryItem, String>` *(1..1, injected via constructor)*
- `LibraryService` `o--` `Repository<Member, String>` *(1..1, injected via constructor)*
- `LibraryService` `o--` `Repository<LoanRecord, String>` *(1..1, injected via constructor)*
- `LibraryService` `o--` `FineCalculationStrategy` *(1..1, default fallback strategy injected)*
- `LibraryService` `o--` `FilePersistenceService` *(1..1, injected via constructor)*
- `LibraryConsoleApp` `o--` `LibraryService` *(1..1, injected via constructor)*
- `LibraryConsoleApp` `o--` `java.util.Scanner` *(1..1, injected via constructor)*

### Associations & Dependencies (`-->` / `..>`)
- `LoanRecord` `-->` `LibraryItem` *(references by `itemId`)*
- `LoanRecord` `-->` `Member` *(references by `memberId`)*
- `Member` `..>` `FineCalculationStrategy` *(returns strategy polymorphically)*
- `FilePersistenceService` `..>` `Repository<T, ID>`, `LibraryItem` (`Book`, `Magazine`, `DVD`), `Member` (`StudentMember`, `StaffMember`), `LoanRecord`, `DataPersistenceException`
- `LibraryService` `..>` `EntityNotFoundException`, `ItemNotAvailableException`, `LoanLimitExceededException`, `DataPersistenceException`
- `Main` `..>` `InMemoryRepository`, `StandardFineStrategy`, `FilePersistenceService`, `LibraryService`, `LibraryConsoleApp`

---

## 3. Compilation & Automated End-to-End Verification

### Compiler Verification
- **JDK:** OpenJDK 21.0.13.1 LTS (`javac 21.0.13.1`)
- **Command:** `javac -Xlint:all -Werror -d out $(find src -name "*.java" | sort)`
- **Result:** **PASS** — 26 `.class` files compiled with **0 errors and 0 warnings**.

### Automated End-to-End Test Results
1. **Pass 1 — Fresh Launch, All Features & Validation:**
   - Verified first-run seeding of 8 items (4 Books, 2 Magazines, 2 DVDs), 5 members (3 Students, 2 Staff), and 3 loans (2 active overdue loans + 1 returned loan with `$2.00` collected fine).
   - Verified invalid input handling (`abc`, `99`, year `999`, malformed email `bad-email`) — caught cleanly without crashing.
   - Verified sorting via `Comparable` (by title) and `Comparator` (by publication year and borrow count).
   - Verified Stream API search (`Nolan`, `java`), adding Book/Magazine/DVD, registering Student/Staff, borrowing available items, catching `ItemNotAvailableException` on unavailable `ITM-1001`, and catching `EntityNotFoundException` on unknown `ITM-9999`.
   - Verified Overdue Loans Report (`LN-5002` Staff 8 days overdue -> `$1.25` after 3-day grace; `LN-5001` Student 6 days overdue -> `$3.00`).
   - Verified returning overdue loan `LN-5001` assessed `$3.00` fine via `StudentDiscountFineStrategy`, updating collected fines to `$5.00` and unpaid accrued fines to `$1.25`.
   - Verified Statistics & Analytics (`Collectors.groupingBy`, `sorted + limit`, `mapToDouble + reduce`) and CSV save on exit.
2. **Pass 2 — CSV Persistence Across Restart:**
   - Restarted `java -cp out com.library.ui.Main` and verified all 11 items, 7 members, 2 active loans, `$5.00` collected fines, and `$1.25` unpaid fines reloaded accurately from `data/*.csv`.
3. **Pass 3 — Corrupt CSV Fault Tolerance:**
   - Appended a malformed row (`CORRUPT_TYPE,BAD,ROW`) to `data/items.csv`; verified `[Warning] Skipping corrupt items.csv row 13: Expected at least 10 columns.` while loading all 11 valid records without crashing.
