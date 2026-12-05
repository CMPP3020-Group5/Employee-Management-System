package com.sait.employee.model;

import com.sait.employee.utils.exception.InvalidDataException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

/**
 * CONCEPT: Abstraction - Employee is an abstract class, and it implements the Reportable interface.
 * CONCEPT: Encapsulation - all fields are private, and the setters check the data.
 * CONCEPT: Inheritance (multiple inheritance) - a Java class can extend only ONE class,
 * but it can implement many interfaces. Employee uses the interface Reportable for this.
 */
public abstract class Employee implements Reportable {
    // Every manager has this position.
    public static final String MANAGER_POSITION = "Department Manager";

    // CONCEPT: Encapsulation - private fields, use getters and setters.
    private int id;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private Department department;
    private String position;
    private Manager manager;

    /** Sets the common data. The setters check each value and throw InvalidDataException. */
    public Employee(String firstName, String lastName, LocalDate dateOfBirth,
                    Department department, String position) throws InvalidDataException {
        setFirstName(firstName);
        setLastName(lastName);
        setDateOfBirth(dateOfBirth);
        this.department = department;
        setPosition(position);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) throws InvalidDataException {
        checkName(firstName);
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) throws InvalidDataException {
        checkName(lastName);
        this.lastName = lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) throws InvalidDataException {
        // Age is counted in whole years.
        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new InvalidDataException("date of birth cannot be in the future.");
        }
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        if (age < 16 || age > 80) {
            throw new InvalidDataException("age must be between 16 and 80.");
        }
        this.dateOfBirth = dateOfBirth;
    }

    public Department getDepartment() {
        return department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) throws InvalidDataException {
        if (!department.hasPosition(position) && !position.equals(MANAGER_POSITION)) {
            throw new InvalidDataException("invalid position for this department.");
        }
        this.position = position;
    }

    /** Returns the manager of this employee, or null if there is none. */
    public Manager getManager() {
        return manager;
    }

    /** Changes the manager and keeps the manager's list of direct reports in sync. */
    public void setManager(Manager newManager) {
        if (manager != null) {
            manager.removeReport(this);
        }
        manager = newManager;
        if (newManager != null) {
            newManager.addReport(this);
        }
    }

    /** The normal pay of this employee. Each subclass has its own rule. */
    public abstract double getPaid();

    /**
     * CONCEPT: Static binding - getPaid() and getPaid(double) are overloaded.
     * The compiler picks the method from the argument types.
     */
    public double getPaid(double bonus) {
        return getPaid() + bonus;
    }

    /** Full-time, Part-time or Manager. */
    public abstract String getTypeName();

    /** Prints "<name> <action> <manager name>." or "<name> has no manager.". */
    protected void printReport(String action) {
        if (manager == null) {
            System.out.println(getFullName() + " has no manager.");
        } else {
            System.out.println(getFullName() + " " + action + " " + manager.getFullName() + ".");
        }
    }

    /**
     * CONCEPT: Static method - one place formats all money values with 2 decimals (HALF_UP).
     */
    public static String formatMoney(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    // Same rules as InputHelper.readName.
    private static void checkName(String name) throws InvalidDataException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("value cannot be empty.");
        }
        if (name.length() > 30) {
            throw new InvalidDataException("name must be at most 30 characters.");
        }
        if (name.contains(",")) {
            throw new InvalidDataException("name cannot contain a comma.");
        }
    }

    @Override
    public String toString() {
        return "ID: " + id
                + " | Name: " + getFullName()
                + " | DOB: " + dateOfBirth
                + " | Dept: " + department.getDisplayName()
                + " | Position: " + position
                + " | Type: " + getTypeName()
                + " | Pay: " + formatMoney(getPaid());
    }
}
