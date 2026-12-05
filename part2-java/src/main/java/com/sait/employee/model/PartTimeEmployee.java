package com.sait.employee.model;

import com.sait.employee.utils.exception.InvalidDataException;

import java.time.LocalDate;

/** CONCEPT: Inheritance - a part-time employee is an Employee. */
public class PartTimeEmployee extends Employee {

    // Pay = hourlyRate * hoursWorked.
    private double hourlyRate;
    private int hoursWorked;

    public PartTimeEmployee(String firstName, String lastName, LocalDate dateOfBirth,
                            Department department, String position,
                            double hourlyRate, int hoursWorked) throws InvalidDataException {
        super(firstName, lastName, dateOfBirth, department, position);
        // Payroll department has no part-time employees.
        if (department == Department.PAYROLL) {
            throw new InvalidDataException("payroll employees must be full-time.");
        }
        setHourlyRate(hourlyRate);
        setHoursWorked(hoursWorked);
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) throws InvalidDataException {
        if (!(hourlyRate > 0 && hourlyRate <= 200.00)) {
            throw new InvalidDataException("hourly rate must be greater than 0 and at most 200.00.");
        }
        this.hourlyRate = hourlyRate;
    }

    public int getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(int hoursWorked) throws InvalidDataException {
        if (hoursWorked < 0 || hoursWorked > 80) {
            throw new InvalidDataException("hours must be between 0 and 80.");
        }
        this.hoursWorked = hoursWorked;
    }

    // CONCEPT: Polymorphism - each class has its own getPaid().
    @Override
    public double getPaid() {
        return hourlyRate * hoursWorked;
    }

    /** CONCEPT: Static binding - another overload, chosen at compile time when the argument is an int. */
    public double getPaid(int extraHours) {
        return hourlyRate * (hoursWorked + extraHours);
    }

    @Override
    public String getTypeName() {
        return "Part-time";
    }

    @Override
    public void reportToManager() {
        printReport("submits the weekly timesheet to");
    }
}
