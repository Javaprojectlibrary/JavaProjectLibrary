package com.library.model;

import com.library.strategy.FineCalculationStrategy;
import com.library.strategy.StaffFineStrategy;

import java.util.Set;

/**
 * Concrete member representing faculty or university staff.
 * Allowed up to 10 concurrent loans with staff fine policy and grace period.
 * Level 3 of Hierarchy #2: Person -> Member -> StaffMember.
 */
public class StaffMember extends Member {

    public static final int STAFF_BORROW_LIMIT = 10;

    private String department;
    private final FineCalculationStrategy fineStrategy;

    public StaffMember(String name, String email, String department) {
        super(name, email, STAFF_BORROW_LIMIT);
        setDepartment(department);
        this.fineStrategy = new StaffFineStrategy();
    }

    public StaffMember(
            String id,
            String name,
            String email,
            Set<String> activeLoanIds,
            String department) {
        super(id, name, email, STAFF_BORROW_LIMIT, activeLoanIds);
        setDepartment(department);
        this.fineStrategy = new StaffFineStrategy();
    }

    public String getDepartment() {
        return department;
    }

    public final void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff department must not be blank.");
        }
        this.department = department.trim();
    }

    @Override
    public String getMemberType() {
        return "Staff";
    }

    @Override
    public FineCalculationStrategy getFineStrategy() {
        return fineStrategy;
    }

    @Override
    public String getDetails() {
        return "Dept: " + department;
    }

    @Override
    public String toCsvRow() {
        return String.join(
                ",",
                "STAFF",
                escapeCsv(getId()),
                escapeCsv(getName()),
                escapeCsv(getEmail()),
                escapeCsv(formatActiveLoansForCsv()),
                escapeCsv(department));
    }
}
