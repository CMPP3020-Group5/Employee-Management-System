package com.sait.employee.utils;

import com.sait.employee.model.Employee;
import com.sait.employee.utils.exception.PayrollMathException;

import java.util.List;

/** Simple payroll math for the Payroll summary. */
public class PayrollCalculator {

    /** Adds up the pay of all employees. */
    public static double totalPay(List<Employee> employees) {
        double total = 0;
        for (Employee employee : employees) {
            total += employee.getPaid();
        }
        return total;
    }

    /** Checks the size first, so we never divide by zero. */
    public static double averagePay(List<Employee> employees) throws PayrollMathException {
        if (employees.isEmpty()) {
            throw new PayrollMathException("cannot calculate the average of zero employees.");
        }
        return totalPay(employees) / employees.size();
    }
}
