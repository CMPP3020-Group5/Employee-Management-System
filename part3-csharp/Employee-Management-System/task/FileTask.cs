
using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Linq;
using System.Text;
using System.Threading;
using System.Threading.Tasks;
using Employee_Management_System.utils.exception;
using Employee_Management_System.model;
using Employee_Management_System.repository;
using InvalidDataException = Employee_Management_System.utils.exception.InvalidDataException;

namespace Employee_Management_System
{
    public class FileTask
    {
        // SAVE writes the file, LOAD reads the file.
        public enum Mode
        {
            SAVE,
            LOAD
        }

        private static readonly object FILE_LOCK = new object();

        private const string HEADER =
            "TYPE,ID,FIRST,LAST,DOB,DEPARTMENT,POSITION,MANAGER_ID,PAY_A,PAY_B";

        // Simulates a slow disk.
        private const int DELAY_MS = 200;

        private readonly EmployeeRepository repository;
        private readonly string fileName;
        private readonly Mode mode;

        public FileTask(EmployeeRepository repository, string fileName, Mode mode)
        {
            this.repository = repository;
            this.fileName = fileName;
            this.mode = mode;
        }

        public void run()
        {
            try
            {
                Thread.Sleep(DELAY_MS);

                lock (FILE_LOCK)
                {
                    if (mode == Mode.SAVE)
                    {
                        Save();
                    }
                    else
                    {
                        Load();
                    }
                }
            }
            catch (EmployeeException e)
            {
                // Errors stay inside the task, so we print them here.
                Console.WriteLine("[ERROR]: " + e.Message);
            }
            catch (ThreadInterruptedException)
            {
                Thread.CurrentThread.Interrupt();
            }
        }

        // Writes one line for each employee.
        private void Save()
        {
            List<Employee> employees = repository.getAll();

            try
            {
                using (StreamWriter writer = new StreamWriter(
                    fileName, false, new UTF8Encoding(false)))
                {
                    writer.WriteLine(HEADER);

                    foreach (Employee employee in employees)
                    {
                        Thread.Sleep(DELAY_MS);
                        writer.WriteLine(ToCsvLine(employee));
                    }
                }
            }
            catch (IOException)
            {
                throw new DataFileException("Cannot write " + fileName);
            }

            Console.WriteLine(
                $"Saved {employees.Count} employees to {fileName}.");
        }

        // Reads the file. A bad line is reported and skipped.
        private void Load()
        {
            if (!File.Exists(fileName))
            {
                throw new DataFileException(
                    "data file not found: " + fileName);
            }

            List<Employee> loaded = new List<Employee>();

            try
            {
                using (StreamReader reader = new StreamReader(
                    fileName, Encoding.UTF8))
                {
                    string? line;
                    int lineNumber = 0;

                    while ((line = reader.ReadLine()) != null)
                    {
                        lineNumber++;

                        if (lineNumber == 1 || string.IsNullOrWhiteSpace(line))
                        {
                            continue;
                        }

                        try
                        {
                            loaded.Add(ParseLine(line, loaded));
                            Thread.Sleep(DELAY_MS);
                        }
                        catch (EmployeeException e)
                        {
                            Console.WriteLine(
                                $"[ERROR]: invalid data in line {lineNumber}: {e.Message}");
                        }
                    }
                }
            }
            catch (IOException)
            {
                throw new DataFileException(
                    "Cannot read " + fileName);
            }

            repository.ReplaceAll(loaded);

            Console.WriteLine(
                $"Loaded {loaded.Count} employees from {fileName}.");
        }

        // Turns one employee into one CSV line.
        private string ToCsvLine(Employee employee)
        {
            string type;
            string payA;
            string payB = "";

            if (employee is Manager manager)
            {
                type = "MANAGER";
                payA = Employee.formatMoney(manager.getMonthlySalary());
            }
            else if (employee is FullTimeEmployee fullTime)
            {
                type = "FULLTIME";
                payA = Employee.formatMoney(fullTime.getMonthlySalary());
            }
            else if (employee is PartTimeEmployee partTime)
            {
                type = "PARTTIME";
                payA = Employee.formatMoney(partTime.getHourlyRate());
                payB = partTime.getHoursWorked().ToString(
                    CultureInfo.InvariantCulture);
            }
            else
            {
                throw new InvalidOperationException(
                    "Unknown employee type.");
            }

            int managerId = employee.getManager() == null
                ? 0
                : employee.getManager().getId();

            return type + "," +
                   employee.getId() + "," +
                   employee.getFirstName() + "," +
                   employee.getLastName() + "," +
                   employee.getDateOfBirth().ToString("yyyy-MM-dd") + "," +
                   employee.getDepartment().getDisplayName().ToUpper() + "," +
                   employee.getPosition() + "," +
                   managerId + "," +
                   payA + "," +
                   payB;
        }

        /// <summary>
        /// Builds one employee from one CSV line.
        /// Throws InvalidDataException when the line is bad.
        /// </summary>
        private Employee ParseLine(string line, List<Employee> loaded)
        {
            string[] parts = line.Split(',');

            if (parts.Length != 10)
            {
                throw new InvalidDataException("Expected 10 columns.");
            }

            try
            {
                int id = int.Parse(parts[1].Trim());

                if (id < 1)
                {
                    throw new InvalidDataException("Invalid ID.");
                }

                foreach (Employee employee in loaded)
                {
                    if (employee.getId() == id)
                    {
                        throw new InvalidDataException("Duplicate ID.");
                    }
                }

                DateOnly dateOfBirth;

                try
                {
                    dateOfBirth = DateOnly.ParseExact(
                        parts[4].Trim(), "yyyy-MM-dd");
                }
                catch (FormatException)
                {
                    throw new InvalidDataException(
                        "invalid date, use yyyy-MM-dd.");
                }

                Department department =
                    Department.fromCode(parts[5].Trim());

                string position = parts[6].Trim();

                int managerId = int.Parse(parts[7].Trim());

                double payA = double.Parse(
                    parts[8].Trim(),
                    CultureInfo.InvariantCulture);

                Manager? manager = null;

                if (managerId != 0)
                {
                    foreach (Employee employee in loaded)
                    {
                        if (employee.getId() == managerId &&
                            employee is Manager foundManager)
                        {
                            manager = foundManager;
                            break;
                        }
                    }

                    if (manager == null)
                    {
                        throw new InvalidDataException(
                            "manager not found.");
                    }
                }

                Employee employeeResult;

                string type = parts[0].Trim();

                if (type == "MANAGER")
                {
                    if (position != Employee.MANAGER_POSITION)
                    {
                        throw new InvalidDataException(
                            "Invalid position for this department.");
                    }

                    employeeResult = new Manager(
                        parts[2].Trim(),
                        parts[3].Trim(),
                        dateOfBirth,
                        department,
                        payA);
                }
                else if (type == "FULLTIME")
                {
                    employeeResult = new FullTimeEmployee(
                        parts[2].Trim(),
                        parts[3].Trim(),
                        dateOfBirth,
                        department,
                        position,
                        payA);
                }
                else if (type == "PARTTIME")
                {
                    int hours = int.Parse(parts[9].Trim());

                    employeeResult = new PartTimeEmployee(
                        parts[2].Trim(),
                        parts[3].Trim(),
                        dateOfBirth,
                        department,
                        position,
                        payA,
                        hours);
                }
                else
                {
                    throw new InvalidDataException("Unknown type.");
                }

                employeeResult.setId(id);
                employeeResult.setManager(manager);

                return employeeResult;
            }
            catch (FormatException)
            {
                throw new InvalidDataException("invalid number.");
            }
            catch (OverflowException)
            {
                throw new InvalidDataException("Number is out of range.");
            }
            catch (ArgumentException)
            {
                throw new InvalidDataException("Invalid department.");
            }
        }
    }
}
