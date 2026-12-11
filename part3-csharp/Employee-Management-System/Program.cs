using System.Runtime.ConstrainedExecution;
using System.Runtime.InteropServices;
using Employee_Management_System.demo;
using Employee_Management_System.model;
using Employee_Management_System.repository;
using Employee_Management_System.utils;
using Employee_Management_System.utils.exception;

namespace Employee_Management_System
{
    public class Application
    {
        private const string FILE_NAME = "employees.csv";
        private static readonly List<string> menus = new List<string>();
        private static readonly InputHelper inputHelper = new InputHelper();
        private static readonly EmployeeRepository repository = new EmployeeRepository();

        static Application(){
            menus.Add("1. Add employee");
            menus.Add("2. Display all employees");
            menus.Add("3. Remove employee");
            menus.Add("4. Reporting demo (dynamic binding)");
            menus.Add("5. Pay demo (static binding)");
            menus.Add("6. Payroll summary");
            menus.Add("7. Save to file (background thread)");
            menus.Add("8. Load from file (background thread)");
            menus.Add("9. Exit");
        }


        public static void Main(string[] args)
        {
            try
            {
                while (true)
                {
                    showMenu();
                    int choice = inputHelper.readInt("Choose an option (1-9)", 1, 9);
                    if (choice == 9)
                    {
                        return;
                    }
                    try
                    {
                        runChoice(choice);
                    }
                    catch (EmployeeException e)
                    {
                        Console.WriteLine("[ERROR]: " + e.Message);
                    }

                }
            }
            catch (InputEndedException e)
            {
                Console.WriteLine();
                Console.WriteLine("Input ended.");
            }
            finally
            {
                exit();
            }
        }

        private static void showMenu()
        {
            Console.WriteLine();
            Console.WriteLine("=== SAIT Employee Management System ===");
            foreach (string menu in menus)
            {
                Console.WriteLine(menu);
            }
        }

        private static void runChoice(int choice) 
        {
            switch (choice)
            {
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

        private static void addEmployee()
        {
            char employeeType = inputHelper.readEmployeeType("Employee type (F=Full-time, P=Part-time, M=Manager)");
            string firstName = inputHelper.readName("First name");
            string lastName = inputHelper.readName("Last name");
            DateOnly dateOfBirth = inputHelper.readDate("Date of birth (yyyy-MM-dd)");
            int departmentNumber = inputHelper.readInt("Department (1=Payroll, 2=Staff, 3=Administration, 4=IT)", 1, 4);
            Department department = Department.fromMenuNumber(departmentNumber);

            if (employeeType == 'P' && department == Department.PAYROLL)
            {
                printError("payroll employees must be full-time.");
                return;
            }

            string position = Employee.MANAGER_POSITION;
            if (employeeType != 'M')
            {
                String[] positions = department.getPositions();
                for (int i = 0; i < positions.Length; i++)
                {
                    Console.WriteLine($"{i + 1}. {positions[i]}");
                }
                int number = inputHelper.readInt("Position (1-" + positions.Length + ")", 1, positions.Length);
                position = positions[number - 1];
            }

            Manager manager = readManager();

            Employee employee;

            if (employeeType == 'P')
            {
                double rate = inputHelper.readDouble("Hourly rate", 0.01, 200.00, "hourly rate must be greater than 0 and at most 200.00.");
                int hours = inputHelper.readInt("Hours worked", 0,80, "hours must be between 0 and 80.");
                employee = new PartTimeEmployee(firstName, lastName, dateOfBirth, department, position, rate, hours);

            }
            else
            {
                double salary = inputHelper.readDouble("Monthly salary", 1000.00, 30000.00, "salary must be between 1000.00 and 30000.00.");
                if (employeeType == 'M')
                {
                    employee = new Manager(firstName, lastName, dateOfBirth, department, salary);
                    
                }
                else
                {
                    employee = new FullTimeEmployee(firstName, lastName, dateOfBirth, department, position, salary);

                }
            }
            employee.setId(repository.NextId());
            employee.setManager(manager);
            repository.add(employee);
            Console.WriteLine("Employee added. ID: " + employee.getId());
        }

        private static Manager readManager()
        {
            while (true)
            {
                int id = inputHelper.readInt("Manager ID (0 for none)", 0, 999999);
                if (id == 0)
                {
                    return null;
                }
                try
                {
                    return repository.findManager(id);
                }
                catch (EmployeeNotFoundException e)
                {
                    printError(e.Message);
                }
            }
        }

        private static void displayAll()
        {
            List<Employee> employees = repository.getAll();
            if (employees.Count == 0)
            {
                Console.WriteLine("No employees found.");
                return;
            }
            foreach (Employee employee in employees)
            {
                Console.WriteLine(employee);
            }
        }

        private static void removeEmployee()
        {
            int id = inputHelper.readInt("Employee ID", 1, 999999);
            repository.remove(id);
            Console.WriteLine("Employee removed.");
        }

        private static void payrollSummary()
        {
            List<Employee> employees = repository.getAll();
            double average = PayrollCalculator.averagePay(employees);
            double total = PayrollCalculator.totalPay(employees);
            Console.WriteLine("Total pay: " + Employee.formatMoney(total));
            Console.WriteLine("Average pay: "+ Employee.formatMoney(average));
        }

        private static void runFileTask(FileTask.Mode mode)
        {
            Console.WriteLine(mode == FileTask.Mode.SAVE ? "Save started." : "Load started.");
            FileTask fileTask = new FileTask(repository, FILE_NAME, mode);
            Thread thread = new Thread(fileTask.run);
            thread.Start();
            Console.WriteLine("Main thread is still running.");
            try
            {
                thread.Join();
            }
            catch (ThreadInterruptedException e)
            {
                Thread.CurrentThread.Interrupt();
            }
        }

        private static void printError(String message)
        {
            Console.WriteLine("[ERROR]: " + message);
        }

        private static void exit()
        {
            Console.WriteLine("Goodbye.");
        }

    }
}
