package com.sait.employee.utils.exception;

/**
 * Base class of all employee-related errors.
 * <p>
 * CONCEPT: Exception handling - a custom exception. It extends Exception (checked),
 * so every method must declare it (throws) or catch it (try-catch).
 */
public class EmployeeException extends Exception {
    public EmployeeException(String message) {
        super(message);
    }
}
