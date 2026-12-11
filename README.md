# Университет кітапханасын басқару жүйесі (SFT6207 — Тақырып A1)

**SFT6207** пәніне арналған, таза Java тілінде (сыртқы кітапханаларсыз) жасалған объектіге бағытталған консольдік қосымша. Жобада 3 деңгейлі мұрагерлік иерархиялары, полиморфизм, Strategy жобалау паттерні, арнайы тексерілетін ерекшеліктер (custom checked exceptions), Java Generics пен коллекциялар, NIO.2 арқылы CSV файлдарында деректерді сақтау және Stream API құбырлары толық іске асырылған.

---

## Жоба құрылымы

```text
library-management-system/
├── src/
│   └── com/library/
│       ├── exception/       # Арнайы тексерілетін ерекшеліктер (custom checked exceptions)
│       ├── model/           # Негізгі модельдер және 3 деңгейлі OOP иерархиялары
│       ├── repository/      # Generic Repository<T, ID>, InMemoryRepository, NIO.2 CSV сақтау
│       ├── service/         # LibraryService: бизнес-логика, сұрыптау және Stream API талдауы
│       ├── strategy/        # Кешіктіру айыппұлын есептеуге арналған Strategy паттерні
│       └── ui/              # Интерактивті консольдік интерфейс және Main іске қосу нүктесі
├── out/                     # Компиляцияланған .class файлдары (javac арқылы жасалады)
├── data/                    # Тұрақты CSV қоймасы (items.csv, members.csv, loans.csv)
├── README.md
└── PROJECT_SUMMARY.md       # Барлық кластар мен UML байланыстарының толық тізімі
```

---

## OOP дизайнының негізгі ерекшеліктері

1. **Екі 3 деңгейлі мұрагерлік иерархиясы**:
   - **Каталог иерархиясы**: `Borrowable` (интерфейс) және `Comparable<LibraryItem>` → `LibraryItem` (abstract) → `PrintedItem` (abstract) → `Book`, `Magazine`; сондай-ақ `LibraryItem` → `MediaItem` (abstract) → `DVD`.
   - **Оқырмандар иерархиясы**: `Person` (abstract) → `Member` (abstract) → `StudentMember` (ең көбі 5 зат), `StaffMember` (ең көбі 10 зат).
2. **Таза полиморфизм (`instanceof` тізбектерінсіз)**:
   - Беру мерзімі (`Book`: 14 күн, `Magazine`: 7 күн, `DVD`: 5 күн), іздеу сәйкестігі (`matchesQuery`), сипаттаманы шығару (`getDetails`), CSV форматына түрлендіру (`toCsvRow`) және айыппұл ережесі (`getFineStrategy`) базалық тип сілтемелері арқылы полиморфты түрде шақырылады.
3. **Strategy жобалау паттерні (`com.library.strategy`)**:
   - `FineCalculationStrategy` интерфейсінің 3 нұсқасы бар: `StandardFineStrategy` (күніне \$1.00), `StudentDiscountFineStrategy` (күніне \$0.50) және `StaffFineStrategy` (алғашқы 3 күн тегін, кейін күніне \$0.25).
4. **Арнайы тексерілетін ерекшеліктер (`com.library.exception`)**:
   - `ItemNotAvailableException`, `EntityNotFoundException`, `LoanLimitExceededException` және `DataPersistenceException`.
5. **Generics және коллекциялар (`com.library.repository`)**:
   - `Repository<T, ID>` generic интерфейсі және оны `LinkedHashMap<ID, T>` негізінде іске асыратын `InMemoryRepository<T, ID>` класы.
6. **Ақауға төзімді NIO.2 CSV сақтау жүйесі**:
   - `FilePersistenceService` класы `java.nio.file.Path`, `Files` және `try-with-resources` көмегімен `items.csv`, `members.csv` және `loans.csv` файлдарын оқиды және сақтайды.
   - Алғаш рет іске қосқанда үлгі деректерді (4 кітап, 2 журнал, 2 DVD, 3 студент, 2 қызметкер және 2 мерзімі өткен қарыз) автоматты түрде жүктейді, ал бүлінген CSV жолдарын бағдарламаны құлатпай қауіпсіз өткізіп жібереді.
7. **Сұрыптау (`Comparable` және `Comparator`) + 5 Stream API құбыры (`com.library.service`)**:
   - Атауы бойынша табиғи сұрыптау (`Comparable<LibraryItem>`) және шыққан жылы, атауы мен алыну саны бойынша `Comparator` арқылы сұрыптау.
   - Лямбда-өрнектер мен әдіс сілтемелері (`::`) қолданылған 5 Stream API құбыры:
     1. Кілт сөз / тег бойынша іздеу (`filter`, `sorted`, `collect`)
     2. Мерзімі өткен қарыздар есебі (`filter`, `sorted`, `map`, `collect`)
     3. Жиналған және төленбеген жалпы айыппұлдар сомасы (`filter`, `mapToDouble`, `reduce`)
     4. Категория бойынша материалдар саны (`Collectors.groupingBy`)
     5. Ең көп алынған материалдар рейтингі (`sorted`, `limit`, `collect`)

---

## Жүйелік талаптар

- **Java Development Kit (JDK) 17 немесе 21** (OpenJDK 21 LTS нұсқасында тексерілген)
- Сыртқы кітапханалар, Maven немесе Gradle қажет емес.

---

## Компиляциялау және іске қосу

`library-management-system/` негізгі папкасынан орындаңыз:

### Компиляциялау (барлық ескертулерді қатаң тексерумен)

```bash
javac -Xlint:all -Werror -d out $(find src -name "*.java" | sort)
```

### Іске қосу

```bash
java -cp out com.library.ui.Main
```

> **Кеңес:** Бастапқы үлгі деректерге (2 мерзімі өткен қарызды қоса) қайта оралу үшін `data/*.csv` файлдарын өшіріп, бағдарламаны қайта іске қосыңыз.

---

## Консольдегі жұмыс мысалы

```text
=========================================================================
               UNIVERSITY LIBRARY MANAGEMENT SYSTEM (SFT6207)            
=========================================================================
[Info] First run detected: seeded sample catalog, members, and overdue loans.

----------------------------- MAIN MENU ---------------------------------
  1. View & Sort Library Items
  2. Search Items (Title / Author / Director / Publisher / Tag)
  3. Add New Library Item (Book / Magazine / DVD)
  4. View & Register Members (Student / Staff)
  5. Borrow an Item
  6. Return an Item
  7. Overdue Loans Report
  8. Library Statistics & Analytics
  9. Save & Exit
-------------------------------------------------------------------------
Select an option (1-9): 7

=== OVERDUE LOANS REPORT ===
  [LN-5002] Item: IEEE Software (Magazine)     | Member: Dr. David Chen [Staff]     | Due: 2026-12-03 | Overdue:  8 days | Est. Fine: $1.25
  [LN-5001] Item: Clean Code (Book)            | Member: Alice Johnson [Student]    | Due: 2026-12-05 | Overdue:  6 days | Est. Fine: $3.00
Total Active Overdue Loans : 2
Total Unpaid Accrued Fines : $4.25

Select an option (1-9): 8

=== LIBRARY STATISTICS & ANALYTICS (Stream API) ===
Total Catalog Items        : 8 (Available: 6 | Borrowed: 2)
Total Registered Members   : 5
Active Loans               : 2
Total Collected Fines      : $2.00
Total Unpaid Accrued Fines : $4.25

-- Items Grouped by Category (Collectors.groupingBy) --
  Book         : 4
  DVD          : 2
  Magazine     : 2

-- Top 3 Most Borrowed Items (sorted + limit) --
  #1 [ITM-1002] Effective Java               (Book) - 9 borrows
  #2 [ITM-1007] Inception                    (DVD) - 8 borrows
  #3 [ITM-1001] Clean Code                   (Book) - 7 borrows

Select an option (1-9): 2

--- Search Library Catalog ---
Enter keyword (title, author, director, publisher, or tag): java

=== SEARCH RESULTS FOR 'java' (2) ===
  [ITM-1001] Book     | Clean Code                     (2008) | BORROWED  | Borrows:  7 | Author: Robert C. Martin, ISBN: 978-0132350884, Genre: Software Engineering, 464 pp., Pub: Prentice Hall | Tags: [java, software-engineering, best-practices]
  [ITM-1002] Book     | Effective Java                 (2018) | AVAILABLE | Borrows:  9 | Author: Joshua Bloch, ISBN: 978-0134685991, Genre: Programming, 416 pp., Pub: Addison-Wesley | Tags: [java, oop, programming]

Select an option (1-9): 9
[Success] All library data saved to CSV files in 'data/'. Goodbye!
```
