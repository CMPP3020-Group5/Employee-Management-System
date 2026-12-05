package com.sait.employee.model;

import com.sait.employee.utils.exception.InvalidDataException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** CONCEPT: Inheritance - a Manager is a FullTimeEmployee, which is an Employee. */
public class Manager extends FullTimeEmployee {

    // The employees who report to this manager.
    private final List<Employee> directReports = new ArrayList<>();

    public Manager(String firstName, String lastName, LocalDate dateOfBirth,
                   Department department, double monthlySalary) throws InvalidDataException {
        super(firstName, lastName, dateOfBirth, department, MANAGER_POSITION, monthlySalary);
    }

    public void addReport(Employee employee) {
        directReports.add(employee);
    }

    public void removeReport(Employee employee) {
        directReports.remove(employee);
    }

    /** Returns a copy, so the caller cannot change the real list. */
    public List<Employee> getReports() {
        return new ArrayList<>(directReports);
    }

    @Override
    public String getTypeName() {
        return "Manager";
    }

    @Override
    public void reportToManager() {
        printReport("presents the department summary to");
    }
}
