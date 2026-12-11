package com.library.model;

import com.library.strategy.FineCalculationStrategy;
import com.library.strategy.StudentDiscountFineStrategy;

import java.util.Set;

/**
 * Concrete member representing a university student.
 * Allowed up to 5 concurrent loans with discounted overdue fine rates.
 * Level 3 of Hierarchy #2: Person -> Member -> StudentMember.
 */
public class StudentMember extends Member {

    public static final int STUDENT_BORROW_LIMIT = 5;

    private String major;
    private final FineCalculationStrategy fineStrategy;

    public StudentMember(String name, String email, String major) {
        super(name, email, STUDENT_BORROW_LIMIT);
        setMajor(major);
        this.fineStrategy = new StudentDiscountFineStrategy();
    }

    public StudentMember(
            String id,
            String name,
            String email,
            Set<String> activeLoanIds,
            String major) {
        super(id, name, email, STUDENT_BORROW_LIMIT, activeLoanIds);
        setMajor(major);
        this.fineStrategy = new StudentDiscountFineStrategy();
    }

    public String getMajor() {
        return major;
    }

    public final void setMajor(String major) {
        if (major == null || major.trim().isEmpty()) {
            throw new IllegalArgumentException("Student major must not be blank.");
        }
        this.major = major.trim();
    }

    @Override
    public String getMemberType() {
        return "Student";
    }

    @Override
    public FineCalculationStrategy getFineStrategy() {
        return fineStrategy;
    }

    @Override
    public String getDetails() {
        return "Major: " + major;
    }

    @Override
    public String toCsvRow() {
        return String.join(
                ",",
                "STUDENT",
                escapeCsv(getId()),
                escapeCsv(getName()),
                escapeCsv(getEmail()),
                escapeCsv(formatActiveLoansForCsv()),
                escapeCsv(major));
    }
}
