using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace Employee_Management_System.utils.exception
{
    public class DataFileException : EmployeeException
    {
        public DataFileException(string message) : base(message)
        {

        }
    }
}
