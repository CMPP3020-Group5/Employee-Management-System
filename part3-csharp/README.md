# Part 3: C# program

A command-line Employee Management System written in C#.

## Requirements

- .NET 8 SDK or newer
- No additional NuGet packages required

## How to build and run

Run these commands in the `part3-csharp` folder (the folder containing `Employee-Management-System.csproj`).

```bash
# Build
dotnet build Employee-Management-System.csproj

# Run
dotnet run --project Employee-Management-System.csproj
```

In Visual Studio: open `Employee-Management-System.sln` and run the project.

## How to run the tests

```bash
bash tests/run-csharp-tests.sh
```

Each `tests/<name>.txt` file is used as keyboard input. The program output is saved in `tests/output/<name>.out`.

If a test has a matching `tests/<name>.csv` file, it is copied to `employees.csv` before the run.

Every test starts without an existing `employees.csv`, unless a matching CSV test file is provided.

To compare the C# results with the Java results, run:

```bash
diff -r ../part2-java/tests/output tests/output
```

If the command prints nothing, the output files match.

To check changes to the C# test outputs, run:

```bash
git diff -- tests/output
```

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

All code is organized within the `Employee-Management-System` project.

| Folder / file | Content |
|---|---|
| `Program.cs` | Entry point and application startup |
| `model/` | `Employee` (abstract), `FullTimeEmployee`, `PartTimeEmployee`, `Manager`, `Department`, `Reportable` |
| `repository/` | `EmployeeRepository` (keeps employees in memory) |
| `task/` | `FileTask` (saves or loads the CSV file in a separate thread) |
| `demo/` | `BindingDemo` (dynamic and static binding demos) |
| `utils/` | `InputHelper`, `PayrollCalculator` |
| `Exceptions/` | Custom exceptions |

## Where the main concepts are

Search for `CONCEPT:` in the source code. Each important concept has one comment.

- Inheritance: `FullTimeEmployee`, `PartTimeEmployee`, `Manager`
- Encapsulation: `Employee` (private fields, validation in setters)
- Abstraction: `Employee` (abstract class), `Reportable` (interface)
- Dynamic binding: `BindingDemo` reporting demo
- Static binding: overloaded `getPaid` methods and pay demo
- Exception handling: custom exceptions, caught in the application
- Multithreading: `FileTask` (runs on a separate thread), synchronization in `EmployeeRepository`

## Data file

`employees.csv` is created in the application's working directory. It is not saved in Git.

```text
TYPE,ID,FIRST,LAST,DOB,DEPARTMENT,POSITION,MANAGER_ID,PAY_A,PAY_B
MANAGER,1001,Amy,Lee,1980-03-12,STAFF,Department Manager,0,6000.00,
FULLTIME,1002,Jason,Wu,1990-05-01,STAFF,Senior Instructor,1001,4500.00,
PARTTIME,1003,Sam,Low,2001-05-20,IT,IT Support,1001,20.00,50
```

- `PAY_A` is the monthly salary (full-time, manager) or hourly rate (part-time).
- `PAY_B` is the hours worked (part-time only).

The C# and Java applications use the same CSV structure to support cross-language file compatibility.
