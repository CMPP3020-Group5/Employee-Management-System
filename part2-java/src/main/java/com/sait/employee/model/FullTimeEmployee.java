package com.sait.employee.model;

import com.sait.employee.utils.exception.InvalidDataException;

import java.time.LocalDate;

/** CONCEPT: Inheritance - a full-time employee is an Employee. */
public class FullTimeEmployee extends Employee {

    // Money per month.
    private double monthlySalary;

    public FullTimeEmployee(String firstName, String lastName, LocalDate dateOfBirth,
                            Department department, String position,
                            double monthlySalary) throws InvalidDataException {
        super(firstName, lastName, dateOfBirth, department, position);
        setMonthlySalary(monthlySalary);
    }

    public double getMonthlySalary() {
        return monthlySalary;
    }

    public void setMonthlySalary(double monthlySalary) throws InvalidDataException {
        // This form also rejects NaN.
        if (!(monthlySalary >= 1000.00 && monthlySalary <= 30000.00)) {
            throw new InvalidDataException("salary must be between 1000.00 and 30000.00.");
        }
        this.monthlySalary = monthlySalary;
    }

    // CONCEPT: Polymorphism - each class has its own getPaid().
    @Override
    public double getPaid() {
        return monthlySalary;
    }

    @Override
    public String getTypeName() {
        return "Full-time";
    }

    @Override
    public void reportToManager() {
        printReport("submits the monthly report to");
    }
}
