package com.sait.employee.model;

/**
 * The four departments. The order matches the menu numbers 1 to 4.
 */
public enum Department {
    PAYROLL("Payroll", "Payroll Clerk", "Payroll Analyst", "Payroll Supervisor"),
    STAFF("Staff", "Senior Instructor", "Junior Instructor", "Adjunct Instructor"),
    ADMINISTRATION("Administration", "Administrative Assistant", "Administrative Coordinator", "Administrator"),
    IT("IT", "IT Support", "Developer", "System Administrator");

    // Text for the screen, and the allowed positions of this department.
    private final String displayName;
    private final String[] positions;

    Department(String displayName, String... positions) {
        this.displayName = displayName;
        this.positions = positions;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Returns a copy, so the caller cannot change the real list. */
    public String[] getPositions() {
        return positions.clone();
    }

    public boolean hasPosition(String position) {
        for (String p : positions) {
            if (p.equals(position)) {
                return true;
            }
        }
        return false;
    }

    /** Converts the menu number (1 to 4) to a department. */
    public static Department fromMenuNumber(int number) {
        return values()[number - 1];
    }
}
