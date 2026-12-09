using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using Employee_Management_System.utils.exception;
using InvalidDataException = Employee_Management_System.utils.exception.InvalidDataException;

namespace Employee_Management_System.model
{
    public class PartTimeEmployee : Employee
    {
        private double hourlyRate;
        private int hoursWorked;

        public PartTimeEmployee(string firstName, string lastName, DateOnly dateOfBirth, Department department, string position, double hourlyRate, int hoursWorked) : base(firstName, lastName, dateOfBirth, department, position)
        {
            if (department == Department.PAYROLL)
            {
                throw new InvalidDataException("payroll employees must be full-time.");
            }
            setHourlyRate(hourlyRate);
            setHoursWorked(hoursWorked);
        }

        public double getHourlyRate()
        {
            return hourlyRate;
        }

        public void setHourlyRate(double hourlyRate)
        {
            if (!(hourlyRate > 0 && hourlyRate <= 200.00))
            {
                throw new InvalidDataException("hourly rate must be greater than 0 and at most 200.00.");
            }
            this.hourlyRate = hourlyRate;
        }

        public int getHoursWorked()
        {
            return hoursWorked;
        }

        public void setHoursWorked(int hoursWorked)
        {
            if (hoursWorked <0 || hoursWorked > 80)
            {
                throw new InvalidDataException("hours must be between 0 and 80.");
            }
            this.hoursWorked = hoursWorked;
        }

        public override double getPaid()
        {
            return hourlyRate * hoursWorked;
        }

        public double getPaid(int extraHours)
        {
            return hourlyRate * (hoursWorked + extraHours);
        }

        public override string getTypeName()
        {
            return "Part-time";
        }

        public override void reportToManager()
        {
            printReport("submits the weekly timesheet to");
        }
    }
}
