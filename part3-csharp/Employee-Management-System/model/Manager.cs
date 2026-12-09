using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace Employee_Management_System.model
{
    public class Manager : FullTimeEmployee
    {
        private readonly List<Employee> directReports = new();
        public Manager(string firstName, string lastName, DateOnly dateOfBirth, Department department, double monthlySalary) : base(firstName, lastName, dateOfBirth, department, MANAGER_POSITION, monthlySalary)
        {
        }

        public void addReport(Employee employee)
        {
            directReports.Add(employee);
        }

        public void removeReport(Employee employee)
        {
            directReports.Remove(employee);
        }

        public List<Employee> getReports()
        {
            return new List<Employee>(directReports);

        }

        public override string getTypeName()
        {
            return "Manager";
        }

        public override void reportToManager()
        {
            printReport("presents the department summary to");
        }
    }
}
