package com.sait.employee.repository;

import com.sait.employee.model.Employee;
import com.sait.employee.model.Manager;
import com.sait.employee.utils.exception.EmployeeException;
import com.sait.employee.utils.exception.EmployeeNotFoundException;
import com.sait.employee.utils.exception.InvalidDataException;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps all employees in memory.
 * CONCEPT: Multithreading - the main thread and the file thread both use this list,
 * so every method is synchronized (only one thread can run a method at a time).
 */
public class EmployeeRepository {

    // The list is private, so only the methods below can change it.
    private final List<Employee> employees = new ArrayList<>();
    private int nextId = 1001;

    /** Gives the next free ID. IDs start at 1001 and are never used twice. */
    public synchronized int nextId() {
        return nextId++;
    }

    public synchronized void add(Employee employee) {
        employees.add(employee);
    }

    /** Returns a copy, in the order the employees were added. */
    public synchronized List<Employee> getAll() {
        return new ArrayList<>(employees);
    }

    public synchronized Employee findById(int id) throws EmployeeNotFoundException {
        for (Employee employee : employees) {
            if (employee.getId() == id) {
                return employee;
            }
        }
        throw new EmployeeNotFoundException("employee not found.");
    }

    /** Finds a manager. Throws if the ID does not exist or is not a manager. */
    public synchronized Manager findManager(int id) throws EmployeeNotFoundException {
        for (Employee employee : employees) {
            if (employee.getId() == id && employee instanceof Manager) {
                return (Manager) employee;
            }
        }
        throw new EmployeeNotFoundException("manager not found.");
    }

    /** Removes an employee. A manager with direct reports cannot be removed. */
    public synchronized void remove(int id) throws EmployeeException {
        Employee employee = findById(id);
        if (employee instanceof Manager && !((Manager) employee).getReports().isEmpty()) {
            throw new InvalidDataException("manager still has direct reports.");
        }
        employee.setManager(null);
        employees.remove(employee);
    }

    /** Used by the load task. New IDs continue after the highest loaded ID. */
    public synchronized void replaceAll(List<Employee> newEmployees) {
        employees.clear();
        employees.addAll(newEmployees);
        for (Employee employee : newEmployees) {
            if (employee.getId() >= nextId) {
                nextId = employee.getId() + 1;
            }
        }
    }
}
