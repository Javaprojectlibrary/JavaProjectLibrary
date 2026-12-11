package com.library.ui;

import com.library.model.LibraryItem;
import com.library.model.LoanRecord;
import com.library.model.Member;
import com.library.repository.FilePersistenceService;
import com.library.repository.InMemoryRepository;
import com.library.repository.Repository;
import com.library.service.LibraryService;
import com.library.strategy.FineCalculationStrategy;
import com.library.strategy.StandardFineStrategy;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

/**
 * Application entry point for the SFT6207 Library Management System.
 * Wires repositories, fine strategy, CSV persistence, service layer, and console UI.
 */
public class Main {

    public static void main(String[] args) {
        Repository<LibraryItem, String> itemRepository = new InMemoryRepository<>();
        Repository<Member, String> memberRepository = new InMemoryRepository<>();
        Repository<LoanRecord, String> loanRepository = new InMemoryRepository<>();

        FineCalculationStrategy defaultFineStrategy = new StandardFineStrategy();
        Path dataDir = Paths.get("data");
        FilePersistenceService persistenceService = new FilePersistenceService(dataDir);

        LibraryService libraryService = new LibraryService(
                itemRepository,
                memberRepository,
                loanRepository,
                defaultFineStrategy,
                persistenceService);

        try (Scanner scanner = new Scanner(System.in)) {
            LibraryConsoleApp app = new LibraryConsoleApp(libraryService, scanner);
            app.start();
        }
    }
}
