using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using Employee_Management_System.model;
using Employee_Management_System.utils.exception;

namespace Employee_Management_System.utils
{
    public class PayrollCalculator
    {
        public static double totalPay(List<Employee> employees)
        {
            double total = 0;
            foreach (Employee employee in employees)
            {
                total += employee.getPaid();
            }
            return total;
        }

        public static double averagePay(List<Employee> employees)
        {
            if (employees.Count == 0)
            {
                throw new PayrollMathException("cannot calculate the average of zero employees.");
            }
            return totalPay(employees) / employees.Count;
        }
    }
}
