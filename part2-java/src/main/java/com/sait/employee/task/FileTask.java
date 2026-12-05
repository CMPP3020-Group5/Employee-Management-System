package com.sait.employee.task;

import com.sait.employee.model.Department;
import com.sait.employee.model.Employee;
import com.sait.employee.model.FullTimeEmployee;
import com.sait.employee.model.Manager;
import com.sait.employee.model.PartTimeEmployee;
import com.sait.employee.repository.EmployeeRepository;
import com.sait.employee.utils.exception.DataFileException;
import com.sait.employee.utils.exception.EmployeeException;
import com.sait.employee.utils.exception.InvalidDataException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONCEPT: Multithreading - this Runnable saves or loads the CSV file in a background thread.
 * FILE_LOCK makes sure only one file operation runs at a time.
 */
public class FileTask implements Runnable {

    // SAVE writes the file, LOAD reads the file.
    public enum Mode { SAVE, LOAD }

    private static final Object FILE_LOCK = new Object();
    private static final String HEADER = "TYPE,ID,FIRST,LAST,DOB,DEPARTMENT,POSITION,MANAGER_ID,PAY_A,PAY_B";
    // Simulates a slow disk, and makes the output order the same every time.
    private static final int DELAY_MS = 200;

    private final EmployeeRepository repository;
    private final String fileName;
    private final Mode mode;

    public FileTask(EmployeeRepository repository, String fileName, Mode mode) {
        this.repository = repository;
        this.fileName = fileName;
        this.mode = mode;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(DELAY_MS);
            synchronized (FILE_LOCK) {
                if (mode == Mode.SAVE) {
                    save();
                } else {
                    load();
                }
            }
        } catch (EmployeeException e) {
            // Errors stay inside the thread, so we print them here.
            System.out.println("[ERROR]: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Writes one line for each employee.
    private void save() throws EmployeeException, InterruptedException {
        List<Employee> employees = repository.getAll();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            writer.write(HEADER + "\n");
            for (Employee employee : employees) {
                Thread.sleep(DELAY_MS);
                writer.write(toCsvLine(employee) + "\n");
            }
        } catch (IOException e) {
            throw new DataFileException("cannot write " + fileName);
        }
        System.out.println("Saved " + employees.size() + " employees to " + fileName + ".");
    }

    // Reads the file. A bad line is reported and skipped.
    private void load() throws EmployeeException, InterruptedException {
        if (!new File(fileName).exists()) {
            throw new DataFileException("data file not found: " + fileName);
        }
        List<Employee> loaded = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 || line.trim().isEmpty()) {
                    continue; // header line or empty line
                }
                try {
                    loaded.add(parseLine(line, loaded));
                    Thread.sleep(DELAY_MS);
                } catch (EmployeeException e) {
                    System.out.println("[ERROR]: invalid data in line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new DataFileException("cannot read " + fileName);
        }
        repository.replaceAll(loaded);
        System.out.println("Loaded " + loaded.size() + " employees from " + fileName + ".");
    }

    // Turns one employee into one CSV line.
    private String toCsvLine(Employee employee) {
        String type;
        String payA;
        String payB = "";
        if (employee instanceof Manager) {
            type = "MANAGER";
            payA = Employee.formatMoney(((Manager) employee).getMonthlySalary());
        } else if (employee instanceof FullTimeEmployee) {
            type = "FULLTIME";
            payA = Employee.formatMoney(((FullTimeEmployee) employee).getMonthlySalary());
        } else {
            PartTimeEmployee partTime = (PartTimeEmployee) employee;
            type = "PARTTIME";
            payA = Employee.formatMoney(partTime.getHourlyRate());
            payB = String.valueOf(partTime.getHoursWorked());
        }
        int managerId = employee.getManager() == null ? 0 : employee.getManager().getId();
        return type + "," + employee.getId() + "," + employee.getFirstName() + "," + employee.getLastName()
                + "," + employee.getDateOfBirth() + "," + employee.getDepartment().name()
                + "," + employee.getPosition() + "," + managerId + "," + payA + "," + payB;
    }

    /** Builds one employee from one CSV line. Throws InvalidDataException when the line is bad. */
    private Employee parseLine(String line, List<Employee> loaded) throws EmployeeException {
        String[] parts = line.split(",", -1);
        if (parts.length != 10) {
            throw new InvalidDataException("expected 10 columns.");
        }
        try {
            int id = Integer.parseInt(parts[1].trim());
            if (id < 1) {
                throw new InvalidDataException("invalid ID.");
            }
            for (Employee employee : loaded) {
                if (employee.getId() == id) {
                    throw new InvalidDataException("duplicate ID.");
                }
            }
            LocalDate dateOfBirth = LocalDate.parse(parts[4].trim());
            Department department = Department.valueOf(parts[5].trim());
            String position = parts[6].trim();
            int managerId = Integer.parseInt(parts[7].trim());
            double payA = Double.parseDouble(parts[8].trim());

            Manager manager = null;
            if (managerId != 0) {
                for (Employee employee : loaded) {
                    if (employee.getId() == managerId && employee instanceof Manager) {
                        manager = (Manager) employee;
                    }
                }
                if (manager == null) {
                    throw new InvalidDataException("manager not found.");
                }
            }

            Employee employee;
            String type = parts[0].trim();
            if (type.equals("MANAGER")) {
                if (!position.equals(Employee.MANAGER_POSITION)) {
                    throw new InvalidDataException("invalid position for this department.");
                }
                employee = new Manager(parts[2].trim(), parts[3].trim(), dateOfBirth, department, payA);
            } else if (type.equals("FULLTIME")) {
                employee = new FullTimeEmployee(parts[2].trim(), parts[3].trim(), dateOfBirth,
                        department, position, payA);
            } else if (type.equals("PARTTIME")) {
                int hours = Integer.parseInt(parts[9].trim());
                employee = new PartTimeEmployee(parts[2].trim(), parts[3].trim(), dateOfBirth,
                        department, position, payA, hours);
            } else {
                throw new InvalidDataException("unknown type.");
            }
            employee.setId(id);
            employee.setManager(manager);
            return employee;
        } catch (NumberFormatException e) {
            throw new InvalidDataException("invalid number.");
        } catch (DateTimeParseException e) {
            throw new InvalidDataException("invalid date, use yyyy-MM-dd.");
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException("invalid department.");
        }
    }
}
