package com.sait.employee;

import com.sait.employee.demo.BindingDemo;
import com.sait.employee.model.Department;
import com.sait.employee.model.Employee;
import com.sait.employee.model.FullTimeEmployee;
import com.sait.employee.model.Manager;
import com.sait.employee.model.PartTimeEmployee;
import com.sait.employee.repository.EmployeeRepository;
import com.sait.employee.task.FileTask;
import com.sait.employee.utils.InputHelper;
import com.sait.employee.utils.PayrollCalculator;
import com.sait.employee.utils.exception.EmployeeException;
import com.sait.employee.utils.exception.EmployeeNotFoundException;
import com.sait.employee.utils.exception.InputEndedException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** The main class: shows the menu and calls the other classes. */
public class Application {

    private static final String FILE_NAME = "employees.csv";
    private static final List<String> menus = new ArrayList<>();
    private static final InputHelper inputHelper = new InputHelper();
    private static final EmployeeRepository repository = new EmployeeRepository();

    static {
        menus.add("1. Add employee");
        menus.add("2. Display all employees");
        menus.add("3. Remove employee");
        menus.add("4. Reporting demo (dynamic binding)");
        menus.add("5. Pay demo (static binding)");
        menus.add("6. Payroll summary");
        menus.add("7. Save to file (background thread)");
        menus.add("8. Load from file (background thread)");
        menus.add("9. Exit");
    }

    public static void main(String[] args) {
        try {
            while (true) {
                showMenu();
                int choice = inputHelper.readInt("Choose an option (1-9)", 1, 9);
                if (choice == 9) {
                    return;
                }
                try {
                    runChoice(choice);
                } catch (EmployeeException e) {
                    // CONCEPT: Exception handling - all employee errors are caught here and printed.
                    printError(e.getMessage());
                }
            }
        } catch (InputEndedException e) {
            System.out.println();
            // The input ended (EOF), for example Ctrl+D or the end of an input file.
            // InputHelper throws InputEndedException, and we catch it only here.
            System.out.println("Input ended.");
        } finally {
            exit();
        }

    }

    // One method for each menu item keeps the code short.
    private static void runChoice(int choice) throws EmployeeException {
        switch (choice) {
            case 1:
                addEmployee();
                break;
            case 2:
                displayAll();
                break;
            case 3:
                removeEmployee();
                break;
            case 4:
                BindingDemo.reportingDemo(repository.getAll());
                break;
            case 5:
                BindingDemo.payDemo();
                break;
            case 6:
                payrollSummary();
                break;
            case 7:
                runFileTask(FileTask.Mode.SAVE);
                break;
            case 8:
                runFileTask(FileTask.Mode.LOAD);
                break;
            default:
                break;
        }
    }

    // An empty line first, then the menu.
    private static void showMenu() {
        System.out.println();
        System.out.println("=== SAIT Employee Management System ===");
        for (String menu : menus) {
            System.out.println(menu);
        }
    }

    // Asks for the data in a fixed order, then creates the employee.
    private static void addEmployee() throws EmployeeException {
        char employeeType = inputHelper.readEmployeeType("Employee type (F=Full-time, P=Part-time, M=Manager)");
        String firstName = inputHelper.readName("First name");
        String lastName = inputHelper.readName("Last name");
        LocalDate dateOfBirth = inputHelper.readDate("Date of birth (yyyy-MM-dd)");
        int departmentNumber = inputHelper.readInt("Department (1=Payroll, 2=Staff, 3=Administration, 4=IT)", 1, 4);
        Department department = Department.fromMenuNumber(departmentNumber);

        if (employeeType == 'P' && department == Department.PAYROLL) {
            printError("payroll employees must be full-time.");
            return;
        }

        String position = Employee.MANAGER_POSITION;
        if (employeeType != 'M') {
            String[] positions = department.getPositions();
            for (int i = 0; i < positions.length; i++) {
                System.out.println((i + 1) + ". " + positions[i]);
            }
            int number = inputHelper.readInt("Position (1-" + positions.length + ")", 1, positions.length);
            position = positions[number - 1];
        }

        Manager manager = readManager();

        Employee employee;
        if (employeeType == 'P') {
            double rate = inputHelper.readDouble("Hourly rate", 0.01, 200.00,
                    "hourly rate must be greater than 0 and at most 200.00.");
            int hours = inputHelper.readInt("Hours worked", 0, 80, "hours must be between 0 and 80.");
            employee = new PartTimeEmployee(firstName, lastName, dateOfBirth, department, position, rate, hours);
        } else {
            double salary = inputHelper.readDouble("Monthly salary", 1000.00, 30000.00,
                    "salary must be between 1000.00 and 30000.00.");
            if (employeeType == 'M') {
                employee = new Manager(firstName, lastName, dateOfBirth, department, salary);
            } else {
                employee = new FullTimeEmployee(firstName, lastName, dateOfBirth, department, position, salary);
            }
        }

        employee.setId(repository.nextId());
        employee.setManager(manager);
        repository.add(employee);
        System.out.println("Employee added. ID: " + employee.getId());
    }

    /** Asks for a manager ID until it is 0 (no manager) or the ID of an existing manager. */
    private static Manager readManager() {
        while (true) {
            int id = inputHelper.readInt("Manager ID (0 for none)", 0, 999999);
            if (id == 0) {
                return null;
            }
            try {
                return repository.findManager(id);
            } catch (EmployeeNotFoundException e) {
                printError(e.getMessage());
            }
        }
    }

    // Prints one line for each employee.
    private static void displayAll() {
        List<Employee> employees = repository.getAll();
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        for (Employee employee : employees) {
            System.out.println(employee);
        }
    }

    // Asks for an ID and removes that employee.
    private static void removeEmployee() throws EmployeeException {
        int id = inputHelper.readInt("Employee ID", 1, 999999);
        repository.remove(id);
        System.out.println("Employee removed.");
    }

    // Prints the total and the average pay.
    private static void payrollSummary() throws EmployeeException {
        List<Employee> employees = repository.getAll();
        // averagePay throws PayrollMathException when the list is empty.
        double average = PayrollCalculator.averagePay(employees);
        double total = PayrollCalculator.totalPay(employees);
        System.out.println("Total pay: " + Employee.formatMoney(total));
        System.out.println("Average pay: " + Employee.formatMoney(average));
    }

    // CONCEPT: Multithreading - the file work runs in a second thread.
    private static void runFileTask(FileTask.Mode mode) {
        System.out.println(mode == FileTask.Mode.SAVE ? "Save started." : "Load started.");
        Thread thread = new Thread(new FileTask(repository, FILE_NAME, mode));
        thread.start();
        // The main thread keeps running while the file thread works.
        System.out.println("Main thread is still running.");
        try {
            // Wait here, so the output order is always the same and the next menu comes after the task.
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // All errors use the same format.
    private static void printError(String message) {
        System.out.println("[ERROR]: " + message);
    }

    // Always the last line of the program.
    private static void exit() {
        System.out.println("Goodbye.");
    }
}
