using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using Employee_Management_System.utils.exception;
using static System.Runtime.InteropServices.JavaScript.JSType;
using InvalidDataException = Employee_Management_System.utils.exception.InvalidDataException;

namespace Employee_Management_System.model
{
    public abstract class Employee : Reportable
    {
        //Every manager has this position
        public const string MANAGER_POSITION = "Department Manager";

        private int id;
        private string firstName;
        private string lastName;
        private DateOnly dateOfBirth;
        private Department department;
        private string position;
        private Manager manager;

        public Employee(string firstName, string lastName, DateOnly dateOfBirth, Department department, string position)
        {
            setFirstName(firstName);
            setLastName(lastName);
            setDateOfBirth(dateOfBirth);
            this.department = department;
            setPosition(position);
        }
        public int getId()
        {
            return id;
        }
        public void setId(int id)
        {
            this.id = id;
        }
        public string getFirstName()
        {
            return firstName;
        }
        public void setFirstName(string firstName)
        {
            checkName(firstName);
            this.firstName = firstName;
        }

        public string getLastName()
        {
            return lastName;
        }

        public void setLastName(string lastName)
        {
            checkName(lastName);
            this.lastName = lastName;
        }

        public string getFullName()
        {
            return firstName + " " + lastName;
        }

        public DateOnly getDateOfBirth()
        {
            return dateOfBirth;
        }

        public void setDateOfBirth(DateOnly dateOfBirth)
        {
            if (dateOfBirth > DateOnly.FromDateTime(DateTime.Now))
            {
                throw new InvalidDataException("date of birth cannot be in the future.");
            }
            int age = DateOnly.FromDateTime(DateTime.Now).Year - dateOfBirth.Year;
            if (dateOfBirth > DateOnly.FromDateTime(DateTime.Now).AddYears(-age))
            {
                age--;
            }
            if (age < 16 || age > 80)
            {
                throw new InvalidDataException("age must be between 16 and 80.");
                
            }
            
            this.dateOfBirth = dateOfBirth;
        }
        public Department getDepartment()
        {
            return department;
        }

        public string getPosition()
        {
            return position;
        }

        public void setPosition(string position)
        {
            if (!department.HasPosition(position) && !position.Equals(MANAGER_POSITION))
            {
                throw new InvalidDataException("position " + position + " is not valid for department " + department.DisplayName);
            }
            this.position = position;
        }

        public Manager getManager()
        {
            return manager;
        }

        public void setManager(Manager newManager)
        {
            if (manager != null)
            {
                manager.removeReport(this);
            }
            manager = newManager;
            if (newManager != null)
            {
                newManager.addReport(this);
            }
        }

        public abstract double getPaid();

        public double getPaid(double bonus)
        {
            return getPaid() + bonus;
        }

        public abstract string getTypeName();

        protected void printReport(string action)
        {
            if(manager == null)
            {
                Console.WriteLine(getFullName() + " has no manager.");

            }
            else
            {
                Console.WriteLine(getFullName() + " " + action + " " + manager.getFullName() + ".");
            }
        }

        public static string formatMoney(double amount)
        {
            return Math.Round(amount,2, MidpointRounding.AwayFromZero).ToString("F2");
        }

        private static void checkName(string name)
        {
            if(name == null || name.Trim().Length == 0)
            {
                throw new InvalidDataException("value cannot be empty.");

            }
            if (name.Contains(","))
            {
                throw new InvalidDataException("name cannot contain a comma.");
            }
            if (name.Length > 30)
            {
                throw new InvalidDataException("name must be at most 30 characters.");

            }
        }

        public override string ToString()
        {
            return "ID: " + id
                + " | Name: " + getFullName()
                + " | DOB: " + dateOfBirth
                + " | Dept: " + department.getDisplayName()
                + " | Position: " + position
                + " | Type: " + getTypeName()
                + " | Pay: " + formatMoney(getPaid());
        }

        public virtual void reportToManager()
        {
            throw new NotImplementedException();
        }
    }
}
