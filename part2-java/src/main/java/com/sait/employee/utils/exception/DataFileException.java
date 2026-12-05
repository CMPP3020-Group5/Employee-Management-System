package com.sait.employee.utils.exception;

/** Thrown when the data file cannot be read or written. */
public class DataFileException extends EmployeeException {
    public DataFileException(String message) {
        super(message);
    }
}
