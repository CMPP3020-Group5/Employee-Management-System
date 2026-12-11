using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using Employee_Management_System.model;

namespace Employee_Management_System.demo
{
    public class BindingDemo
    {
        public static void reportingDemo(List<Employee> employees)
        {
            if (employees.Count == 0)
            {
                Console.WriteLine("No employees found.");
                return;
            }

            Console.WriteLine("=== Reporting Demo ===");
            foreach (Employee employee in employees)
            {
                employee.reportToManager();
            }

            Console.WriteLine("-> The real class of each object decides which method runs (dynamic binding).");
        }


        public static void payDemo()
        {
            try
            {
                FullTimeEmployee fullTime = new FullTimeEmployee("Sample", "Full", new DateOnly(1990, 1, 1), Department.STAFF, "Senior Instructor", 4000.00);
                PartTimeEmployee partTime = new PartTimeEmployee("Sample", "Part", new DateOnly(1995, 1, 1), Department.STAFF, "Adjunct Instructor", 20.00, 50);

                Console.WriteLine("=== Pay demo ===");
                Console.WriteLine("Full-time (monthlys salary 4000.00):");
                printLine("getPaid()", fullTime.getPaid());
                printLine("getPaid(500.0)", fullTime.getPaid(500.0));
                Console.WriteLine("Part-time (rate 20.00, hours 50):");
                printLine("getPaid()", partTime.getPaid());
                printLine("getPaid(10)", partTime.getPaid(10));

                Console.WriteLine("-> The compiler chooses the method from the argument types (static binding).");

            }
            catch (InvalidDataException e)
            {
                Console.WriteLine("[ERROR]: " + e.Message);
            }
        }

        private static void printLine(string label, double amount)
        {
            Console.WriteLine(string.Format("{0,-19}= {1}", label, Employee.formatMoney(amount)));
        }

    }
}
