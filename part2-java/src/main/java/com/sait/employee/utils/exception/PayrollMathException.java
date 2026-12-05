package com.sait.employee.utils.exception;

/** Thrown when a payroll calculation is impossible, for example an average of zero employees. */
public class PayrollMathException extends EmployeeException {
    public PayrollMathException(String message) {
        super(message);
    }
}
