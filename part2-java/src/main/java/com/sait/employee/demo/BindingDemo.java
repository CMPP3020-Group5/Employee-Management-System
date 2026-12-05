package com.sait.employee.demo;

import com.sait.employee.model.Department;
import com.sait.employee.model.Employee;
import com.sait.employee.model.FullTimeEmployee;
import com.sait.employee.model.PartTimeEmployee;
import com.sait.employee.utils.exception.InvalidDataException;

import java.time.LocalDate;
import java.util.List;

/** Two small demos for Part 4: dynamic binding and static binding. */
public class BindingDemo {

    /**
     * CONCEPT: Dynamic binding - the variable type is Employee, but Java runs the
     * reportToManager() of the real object (full-time, part-time or manager) at run time.
     */
    public static void reportingDemo(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        System.out.println("=== Reporting demo ===");
        for (Employee employee : employees) {
            employee.reportToManager();
        }
        System.out.println("-> The real class of each object decides which method runs (dynamic binding).");
    }

    /**
     * CONCEPT: Static binding - the compiler picks the overloaded getPaid() from the argument types.
     * The sample employees are created here, so the demo also works when the list is empty.
     */
    public static void payDemo() {
        try {
            FullTimeEmployee fullTime = new FullTimeEmployee("Sample", "Full", LocalDate.of(1990, 1, 1),
                    Department.STAFF, "Senior Instructor", 4000.00);
            PartTimeEmployee partTime = new PartTimeEmployee("Sample", "Part", LocalDate.of(1995, 1, 1),
                    Department.STAFF, "Adjunct Instructor", 20.00, 50);

            System.out.println("=== Pay demo ===");
            System.out.println("Full-time (monthly salary 4000.00):");
            printLine("getPaid()", fullTime.getPaid());
            printLine("getPaid(500.0)", fullTime.getPaid(500.0));
            System.out.println("Part-time (rate 20.00, hours 50):");
            printLine("getPaid()", partTime.getPaid());
            printLine("getPaid(10)", partTime.getPaid(10));
            System.out.println("-> The compiler chooses the method from the argument types (static binding).");
        } catch (InvalidDataException e) {
            System.out.println("[ERROR]: " + e.getMessage());
        }
    }

    // Prints one aligned line, for example "getPaid()          = 4000.00".
    private static void printLine(String label, double amount) {
        System.out.println(String.format("%-19s= %s", label, Employee.formatMoney(amount)));
    }
}
