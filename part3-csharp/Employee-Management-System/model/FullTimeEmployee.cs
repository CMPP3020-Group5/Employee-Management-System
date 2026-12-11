using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using Employee_Management_System.utils.exception;
using InvalidDataException = Employee_Management_System.utils.exception.InvalidDataException;

namespace Employee_Management_System.model
{
    public class FullTimeEmployee : Employee
    {
        private double monthlySalary;

        public FullTimeEmployee(string firstName, string lastName, DateOnly dateOfBirth, Department department, string position, double monthlySalary) : base(firstName, lastName, dateOfBirth, department, position)
        {
            setMonthlySalary(monthlySalary);
        }

        public double getMonthlySalary()
        {
            return monthlySalary;
        }

        public void setMonthlySalary(double monthlySalary)
        {
            if(!(monthlySalary >= 1000.00 && monthlySalary <= 30000.00))
            {
                throw new InvalidDataException("salary must be between 1000.00 and 30000.00.");
            }
            this.monthlySalary = monthlySalary;
        }

        public override double getPaid()
        {
            return monthlySalary;
        }

        public override string getTypeName()
        {
            return "Full-time";
        }

        public override void reportToManager()
        {
            printReport("submits the monthly report to");
        }
    }
}
