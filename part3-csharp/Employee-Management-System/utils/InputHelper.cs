using System;
using System.Collections.Generic;
using System.Linq;
using System.Numerics;
using System.Runtime.InteropServices;
using System.Text;
using System.Text.RegularExpressions;
using System.Threading.Tasks;
using Employee_Management_System.utils.exception;

namespace Employee_Management_System.utils
{
    public class InputHelper
    {
        public string readNonEmpty(string prompt)
        {
            while (true)
            {
                Console.Write(prompt + ": ");

                
                string input = checkEOF();

                if (input.Trim().Length == 0 || input == null)
                {
                    printError("Value cannot be empty.");
                    continue;
                }
                return input.Trim();
            }
        }

        public string readName(string prompt)
        {
            while (true)
            {
                string name = readNonEmpty(prompt);
                if (name.Length > 30)
                {
                    printError("name must be at most 30 characters.");
                    continue;
                }
                if (name.Contains(","))
                {
                    printError("name cannot contain a comma.");
                    continue;
                }
                return name;
            }
        }

        public int readInt(string prompt, int min, int max)
        {
            return readInt(prompt, min, max, "please enter a whole number between " + min + " and" + max + ".");

        }

        public int readInt(string prompt, int min, int max, string errorMessage)
        {
            while (true)
            {
                Console.Write(prompt + ": ");

                
                string input = checkEOF();

                if (input == null || input.Trim().Length == 0)
                {
                    printError("value cannot be empty.");
                    continue;
                }

                if (!Regex.IsMatch(input.Trim(), @"^[+-]?[0-9]+$"))
                {
                    printError(errorMessage);
                    continue;
                }

                try
                {
                    int value = int.Parse(input.Trim());
                    if (min <= value && value <= max)
                    {
                        return value;
                    }
                    else
                    {
                        printError(errorMessage);
                    }
                }
                catch (FormatException e)
                {
                    printError(errorMessage);
                }
            }
        }


        public DateOnly readDate(string prompt)
        {
            while (true)
            {
                Console.Write(prompt + ": ");

                string input = checkEOF();

                if (input == null || input.Trim().Length == 0)
                {
                    printError("value cannot be empty.");
                    continue;
                }

                try
                {
                    DateOnly date = DateOnly.Parse(input.Trim());
                    if (date > DateOnly.FromDateTime(DateTime.Now))
                    {
                        printError("date of birth cannot be in the future.");
                        continue;

                    }
                    //calculate age 
                    DateOnly today = DateOnly.FromDateTime(DateTime.Now);
                    int age = today.Year - date.Year;
                    if (date > today.AddYears(-age))
                    {
                        age--;
                    }
                    if (age < 16 || age > 80)
                    {
                        printError("age must be between 16 and 80.");
                        continue;
                    }
                    return date;
                }
                catch (FormatException e)
                {
                    printError("invalid date, use yyyy-MM-dd.");
                }
            }
        }


        public double readDouble(string prompt, double min, double max, string errorMessage)
        {
            while (true)
            {
                Console.Write(prompt + ": ");

                
                string input = checkEOF();

                if (input == null || input.Trim().Length == 0)
                {
                    printError("value cannot be empty.");
                    continue;
                }

                if (!Regex.IsMatch(input.Trim(), @"^[+-]?[0-9]+(\.[0-9]+)?$"))
                {
                    printError(errorMessage);
                    continue;
                }

                double value = double.Parse(input.Trim());
                if (min <= value && value <= max)
                {
                    return value;
                }
                printError(errorMessage);
            }
        }

        public char readEmployeeType(string prompt)
        {
            while (true)
            {
                Console.Write(prompt + ": ");

                
                string input = checkEOF();

                if (input == null || input.Trim().Length == 0)
                {
                    printError("value cannot be empty.");
                    continue;
                }

                string employeeType = input.Trim().ToUpper();

                if (!employeeType.Equals("F") && !employeeType.Equals("P") && !employeeType.Equals("M"))
                {
                    printError("Employee type must be F, P or M.");
                    continue;

                }
                return employeeType[0];
            }
        }

        private void printError(string errorMessage)
        {
            Console.WriteLine("[ERROR]: " +errorMessage);
        }

        private string checkEOF()
        {
            string? input = Console.ReadLine();

            if (input == null)
            {
                throw new InputEndedException();
            }

            return input;
        }
    }
}

