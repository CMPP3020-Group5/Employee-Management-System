package com.sait.employee.utils.exception;

/** Thrown when an employee or a manager with the given ID does not exist. */
public class EmployeeNotFoundException extends EmployeeException {
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
