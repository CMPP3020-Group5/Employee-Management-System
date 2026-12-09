using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;



namespace Employee_Management_System.model
{
    public class Department
    {
        // Text for the screen and allowed positions.
        public string DisplayName { get; }
        private readonly string[] positions;

        private Department(string displayName, params string[] positions)
        {
            DisplayName = displayName;
            this.positions = positions;
        }

        public string getDisplayName()
        {
            return DisplayName;
        }
        public string[] getPositions()
        {
            return (string[])positions.Clone();
        }

        public bool HasPosition(string position)
        {
            foreach (string p in positions)
            {
                if (p == position)
                {
                    return true;
                }
            }

            return false;
        }

        // Predefined departments
        public static readonly Department PAYROLL =
            new Department("Payroll", "Payroll Clerk", "Payroll Analyst", "Payroll Supervisor");

        public static readonly Department STAFF =
            new Department("Staff", "Senior Instructor", "Junior Instructor", "Adjunct Instructor");

        public static readonly Department ADMINISTRATION =
            new Department("Administration", "Administrative Assistant", "Administrative Coordinator", "Administrator");

        public static readonly Department IT =
            new Department("IT", "IT Support", "Developer", "System Administrator");

        // Converts menu number (1 to 4) to a department.
        public static Department fromMenuNumber(int number)
        {
            Department[] departments =
            {
                PAYROLL,
                STAFF,
                ADMINISTRATION,
                IT
            };

            if (number < 1 || number > departments.Length)
            {
                throw new ArgumentOutOfRangeException(nameof(number));
            }

            return departments[number - 1];
        }

        public static Department fromCode(string code)
        {
            return code switch
            {
                "PAYROLL" => PAYROLL,
                "STAFF" => STAFF,
                "ADMINISTRATION" => ADMINISTRATION,
                "IT" => IT,
                _ => throw new ArgumentException("Invalid department.")
            };
        }
    }
}


