# Part 2: Java program

A command-line Employee Management System written in Java.

## Requirements

- JDK 21 (Eclipse Temurin 21)
- No other libraries

## How to build and run

Run these commands in the `part2-java` folder.

```bash
# Compile
javac -d out $(find src/main/java -name '*.java')

# Run
java -cp out com.sait.employee.Application
```

In IntelliJ IDEA: open the `part2-java` folder and run the `Application` class.

## How to run the tests

```bash
bash tests/run-tests.sh
```

Each `tests/<name>.txt` file is used as the keyboard input. The program output is saved in `tests/output/<name>.out`.
If a test has a `tests/<name>.csv` file, it is copied to `employees.csv` before the run.
To check a change, run the tests again and look at `git diff tests/output`.

## Menu

| Option | What it does |
|---|---|
| 1 | Add an employee (full-time, part-time or manager) |
| 2 | Display all employees |
| 3 | Remove an employee by ID |
| 4 | Reporting demo (dynamic binding) |
| 5 | Pay demo (static binding) |
| 6 | Payroll summary (total and average pay) |
| 7 | Save to `employees.csv` (background thread) |
| 8 | Load from `employees.csv` (background thread) |
| 9 | Exit |

## Project structure

All code is in `src/main/java/com/sait/employee/`.

| Folder / file | Content |
|---|---|
| `Application.java` | Menu loop, starts everything |
| `model/` | `Employee` (abstract), `FullTimeEmployee`, `PartTimeEmployee`, `Manager`, `Department`, `Reportable` |
| `repository/` | `EmployeeRepository` (keeps the employees in memory) |
| `task/` | `FileTask` (saves or loads the CSV file in a thread) |
| `demo/` | `BindingDemo` (dynamic and static binding demos) |
| `utils/` | `InputHelper` (keyboard input), `PayrollCalculator` |
| `utils/exception/` | Custom exceptions |

## Where the main concepts are

Search for `CONCEPT:` in the source code. Each important concept has one comment.

- Inheritance: `FullTimeEmployee`, `PartTimeEmployee`, `Manager`
- Encapsulation: `Employee` (private fields, setters check the data)
- Abstraction: `Employee` (abstract class), `Reportable` (interface)
- Dynamic binding: `BindingDemo.reportingDemo`
- Static binding: overloaded `getPaid` methods, `BindingDemo.payDemo`
- Exception handling: custom exceptions in `utils/exception/`, caught in `Application`
- Multithreading: `FileTask` (Runnable), `synchronized` in `EmployeeRepository`

## Data file

`employees.csv` is created in the folder where the program runs. It is not saved in Git.

```text
TYPE,ID,FIRST,LAST,DOB,DEPARTMENT,POSITION,MANAGER_ID,PAY_A,PAY_B
MANAGER,1001,Amy,Lee,1980-03-12,STAFF,Department Manager,0,6000.00,
FULLTIME,1002,Jason,Wu,1990-05-01,STAFF,Senior Instructor,1001,4500.00,
PARTTIME,1003,Sam,Low,2001-05-20,IT,IT Support,1001,20.00,50
```

- `PAY_A` is the monthly salary (full-time, manager) or the hourly rate (part-time).
- `PAY_B` is the hours worked (part-time only).
