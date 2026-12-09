using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using Employee_Management_System.model;
using Employee_Management_System.utils.exception;
using InvalidDataException = Employee_Management_System.utils.exception.InvalidDataException;

namespace Employee_Management_System.repository
{
    public class EmployeeRepository
    {
        private List<Employee> employees = new List<Employee>();
        private int nextId = 1001;

        //C# uses lock instead of synchronized, but the idea is the same. We want to make sure that only one thread can access this method at a time.
        private readonly object lockObject = new object();

        public int NextId()
        {
            lock (lockObject)
            {
                return nextId++;
            }
        }

        private readonly object employeeLock = new object();

        public void add(Employee employee)
        {
            lock (employeeLock)
            {
                employees.Add(employee);
            }
        }


        public List<Employee> getAll()
        {
            lock (employeeLock)
            {
                return new List<Employee>(employees);
            }
        }

        public Employee findById(int id)
        {
            lock (employeeLock)
            {
                foreach (Employee employee in employees)
                {
                    if (employee.getId() == id)
                    {
                        return employee;
                    }
                }

                throw new EmployeeNotFoundException("employee not found.");
            }
        }

        public Manager findManager(int id)
        {
            lock (employeeLock)
            {
                foreach (Employee employee in employees)
                {
                    if (employee.getId() == id && employee is Manager manager)
                    {
                        return manager;
                    }
                }

                throw new EmployeeNotFoundException("manager not found.");
            }
        }

        
        /// Removes an employee. A manager with direct reports cannot be removed.
       
        public void remove(int id)
        {
            lock (employeeLock)
            {
                Employee employee = findById(id);

                if (employee is Manager manager && manager.getReports().Count > 0)
                {
                    throw new InvalidDataException("manager still has direct reports.");
                }

                employee.setManager(null);
                employees.Remove(employee);
            }
        }

        
        /// Used by the load task. New IDs continue after the highest loaded ID.
       
        public void ReplaceAll(List<Employee> newEmployees)
        {
            lock (employeeLock)
            {
                employees.Clear();
                employees.AddRange(newEmployees);

                foreach (Employee employee in newEmployees)
                {
                    if (employee.getId() >= nextId)
                    {
                        nextId = employee.getId() + 1;
                    }
                }
            }
        }

    }
}
