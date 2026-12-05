package com.sait.employee.utils.exception;

/** Thrown when a value breaks a validation rule (for example a salary that is too high). */
public class InvalidDataException extends EmployeeException {
    public InvalidDataException(String message) {
        super(message);
    }
}
